package at.fhv.eventmangement.application.services.impl;

import at.fhv.eventmangement.domain.IDs.EventDateId;
import at.fhv.eventmangement.domain.IDs.EventId;
import at.fhv.eventmangement.application.dto.EventBookingDto;
import at.fhv.eventmangement.application.dto.EventParticipantDto;
import at.fhv.eventmangement.application.form.EventBookingForm;
import at.fhv.eventmangement.application.mappers.EventBookingMapper;
import at.fhv.eventmangement.application.mappers.EventParticipantMapper;
import at.fhv.eventmangement.application.services.BookingNumberGenerator;
import at.fhv.eventmangement.application.services.EventBookingService;
import at.fhv.eventmangement.application.services.NotificationService;
import at.fhv.eventmangement.domain.exceptions.CustomerNotFoundException;
import at.fhv.eventmangement.domain.exceptions.EventDateNotFoundException;
import at.fhv.eventmangement.domain.exceptions.EventNotBookableException;
import at.fhv.eventmangement.domain.exceptions.NotEnoughPlacesException;
import at.fhv.eventmangement.domain.model.*;
import at.fhv.eventmangement.domain.repositories.CustomerRepository;
import at.fhv.eventmangement.domain.repositories.EventBookingRepository;
import at.fhv.eventmangement.domain.repositories.EventRepository;
import at.fhv.eventmangement.domain.repositories.InvoiceRepository;
import at.fhv.eventmangement.domain.repositories.UserAccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class EventBookingServiceImpl implements EventBookingService {

    private final EventRepository eventRepository;
    private final EventBookingRepository eventBookingRepository;
    private final UserAccountRepository userAccountRepository;
    private final CustomerRepository customerRepository;
    private final InvoiceRepository invoiceRepository;
    private final BookingNumberGenerator bookingNumberGenerator;
    private final EventBookingMapper eventBookingMapper;
    private final EventParticipantMapper eventParticipantMapper;
    private final NotificationService notificationService;

    public EventBookingServiceImpl(EventRepository eventRepository,
                                   EventBookingRepository eventBookingRepository,
                                   UserAccountRepository userAccountRepository,
                                   CustomerRepository customerRepository,
                                   InvoiceRepository invoiceRepository,
                                   BookingNumberGenerator bookingNumberGenerator,
                                   EventBookingMapper eventBookingMapper,
                                   EventParticipantMapper eventParticipantMapper,
                                   NotificationService notificationService) {
        this.eventRepository = eventRepository;
        this.eventBookingRepository = eventBookingRepository;
        this.userAccountRepository = userAccountRepository;
        this.customerRepository = customerRepository;
        this.invoiceRepository = invoiceRepository;
        this.bookingNumberGenerator = bookingNumberGenerator;
        this.eventBookingMapper = eventBookingMapper;
        this.eventParticipantMapper = eventParticipantMapper;
        this.notificationService = notificationService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public EventBookingDto book(EventId eventId, EventBookingForm form, String username)
            throws EventDateNotFoundException, EventNotBookableException, NotEnoughPlacesException, CustomerNotFoundException {

        Event event = eventRepository.findById(eventId).orElseThrow(EventDateNotFoundException::new);
        EventDate eventDate = event.resolveDateOrThrow(new EventDateId(form.getEventDateId()));
        event.ensureBookable();

        int places = EventBooking.resolvePlaces(form.getEventBookingType(), form.getPlaces());
        int booked = eventBookingRepository.sumBookedPlaces(eventDate.getId());
        event.ensureEnoughPlaces(booked, places);

        Customer customer = currentCustomer(username);
        EventBooking booking = EventBooking.create(
                bookingNumberGenerator.next(),
                event,
                eventDate.getId(),
                customer.getId(),
                form.getEventBookingType(),
                form.getPlaces(),
                booked,
                form.getPaymentMethod()
        );

        EventBooking saved = eventBookingRepository.save(booking);

        // Interim invoice for the check-out review
        invoiceRepository.save(Invoice.createInterimFor(booking, event, customer).setBookingId(saved.getId()));

        // Booking confirmation email (a failed email does not cancel the booking)
        notificationService.notifyBookingConfirmed(customer, saved, event);

        return toBookingDto(saved, customer);
    }

    @Override
    public List<String> getBookingTypes() {
        return Arrays.stream(EventBookingType.values()).map(Enum::name).toList();
    }

    @Override
    public List<String> getPaymentMethods() {
        return Arrays.stream(PaymentMethod.values()).map(Enum::name).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventBookingDto> getBookingsForCurrentCustomer(String username) throws CustomerNotFoundException {
        Customer customer = currentCustomer(username);
        return eventBookingRepository.findByCustomerId(customer.getId()).stream()
                .map(booking -> toBookingDto(booking, customer))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<EventBookingDto> getBookingByNumber(String bookingNumber, String username)
            throws CustomerNotFoundException {
        Customer customer = currentCustomer(username);
        return eventBookingRepository.findByBookingNumber(bookingNumber)
                // a booking of another customer is treated like a booking that does not exist
                .filter(booking -> booking.belongsTo(customer.getId()))
                .map(booking -> toBookingDto(booking, customer));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<EventBookingDto> getNextBookingForCurrentCustomer(String username) throws CustomerNotFoundException {
        LocalDateTime now = LocalDateTime.now();
        Customer customer = currentCustomer(username);
        return eventBookingRepository.findByCustomerId(customer.getId()).stream()
                .filter(booking -> booking.isUpcoming(eventDateOf(booking), now))
                .min(Comparator.comparing(booking -> eventDateOf(booking).getStartTime()))
                .map(booking -> toBookingDto(booking, customer));
    }

    private EventBookingDto toBookingDto(EventBooking booking, Customer customer) {
        return eventBookingMapper.toDto(booking, customer, eventDateOf(booking), participantDtosOf(booking));
    }

    private EventDate eventDateOf(EventBooking booking) {
        return eventRepository.findById(booking.getEventId()).orElseThrow()
                .resolveDateOrPlaceholder(booking.getEventDateId());
    }

    private List<EventParticipantDto> participantDtosOf(EventBooking booking) {
        return booking.getEventParticipants().stream()
                .map(participant -> eventParticipantMapper.toDto(participant, customerOf(participant)))
                .toList();
    }

    private Customer customerOf(EventParticipant participant) {
        if (participant.getCustomerId() == null) {
            return null;
        }
        return customerRepository.findById(participant.getCustomerId()).orElse(null);
    }

    // The booking belongs to the customer linked to the logged-in account
    private Customer currentCustomer(String username) throws CustomerNotFoundException {
        UserAccount account = userAccountRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("No account for logged-in user " + username));
        return customerRepository.findById(account.requireCustomerId())
                .orElseThrow(CustomerNotFoundException::new);
    }
}