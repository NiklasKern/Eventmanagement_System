package at.fhv.eventmangement.application.services.impl;

import at.fhv.eventmangement.domain.IDs.EventDateId;
import at.fhv.eventmangement.domain.IDs.InvoiceId;
import at.fhv.eventmangement.domain.IDs.EventId;
import at.fhv.eventmangement.domain.IDs.EventBookingId;
import at.fhv.eventmangement.domain.IDs.CustomerId;
import at.fhv.eventmangement.application.dto.EventParticipantDto;
import at.fhv.eventmangement.application.dto.InvoiceDto;
import at.fhv.eventmangement.application.dto.InvoiceReviewDto;
import at.fhv.eventmangement.application.form.EventBookingForm;
import at.fhv.eventmangement.application.form.InvoiceForm;
import at.fhv.eventmangement.application.mappers.EventBookingMapper;
import at.fhv.eventmangement.application.mappers.EventMapper;
import at.fhv.eventmangement.application.mappers.EventParticipantMapper;
import at.fhv.eventmangement.application.mappers.InvoiceMapper;
import at.fhv.eventmangement.application.services.InvoiceService;
import at.fhv.eventmangement.domain.exceptions.CustomerNotFoundException;
import at.fhv.eventmangement.domain.exceptions.EventNotFoundException;
import at.fhv.eventmangement.domain.exceptions.InvoiceNotEditableException;
import at.fhv.eventmangement.domain.exceptions.InvoiceNotFoundException;
import at.fhv.eventmangement.domain.model.*;
import at.fhv.eventmangement.domain.repositories.CustomerRepository;
import at.fhv.eventmangement.domain.repositories.EventBookingRepository;
import at.fhv.eventmangement.domain.repositories.EventCategoryRepository;
import at.fhv.eventmangement.domain.repositories.EventOrganizerRepository;
import at.fhv.eventmangement.domain.repositories.EventRepository;
import at.fhv.eventmangement.domain.repositories.InvoiceRepository;
import at.fhv.eventmangement.domain.repositories.UserAccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InvoiceServiceImpl implements InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final EventRepository eventRepository;
    private final EventBookingRepository eventBookingRepository;
    private final UserAccountRepository userAccountRepository;
    private final CustomerRepository customerRepository;
    private final EventCategoryRepository eventCategoryRepository;
    private final EventOrganizerRepository eventOrganizerRepository;
    private final InvoiceMapper invoiceMapper;
    private final EventBookingMapper eventBookingMapper;
    private final EventParticipantMapper eventParticipantMapper;
    private final EventMapper eventMapper;

    public InvoiceServiceImpl(InvoiceRepository invoiceRepository, EventRepository eventRepository,
                              EventBookingRepository eventBookingRepository, UserAccountRepository userAccountRepository,
                              CustomerRepository customerRepository, EventCategoryRepository eventCategoryRepository,
                              EventOrganizerRepository eventOrganizerRepository, InvoiceMapper invoiceMapper,
                              EventBookingMapper eventBookingMapper, EventParticipantMapper eventParticipantMapper,
                              EventMapper eventMapper) {
        this.invoiceRepository = invoiceRepository;
        this.eventRepository = eventRepository;
        this.eventBookingRepository = eventBookingRepository;
        this.userAccountRepository = userAccountRepository;
        this.customerRepository = customerRepository;
        this.eventCategoryRepository = eventCategoryRepository;
        this.eventOrganizerRepository = eventOrganizerRepository;
        this.invoiceMapper = invoiceMapper;
        this.eventBookingMapper = eventBookingMapper;
        this.eventParticipantMapper = eventParticipantMapper;
        this.eventMapper = eventMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public InvoiceDto previewInvoice(EventId eventId, EventBookingForm form, String username)
            throws EventNotFoundException, CustomerNotFoundException {

        Event event = eventRepository.findById(eventId).orElseThrow(EventNotFoundException::new);
        Customer customer = currentCustomer(username);

        EventBooking booking = EventBooking.createPreview(
                event,
                new EventDateId(form.getEventDateId()),
                customer.getId(),
                form.getEventBookingType(),
                form.getPlaces(),
                form.getPaymentMethod()
        );

        return invoiceMapper.toDto(Invoice.createInterimFor(booking, event, customer));
    }

    @Override
    @Transactional(readOnly = true)
    public InvoiceDto getInvoice(InvoiceId id, String username) throws InvoiceNotFoundException {
        return invoiceMapper.toDto(ownInvoice(id, username).invoice());
    }

    @Override
    @Transactional(readOnly = true)
    public InvoiceDto getInvoiceForBooking(EventBookingId bookingId) throws InvoiceNotFoundException {
        return invoiceMapper.toDto(invoiceRepository.findByBookingId(bookingId)
                .orElseThrow(InvoiceNotFoundException::new));
    }

    @Override
    @Transactional(readOnly = true)
    public InvoiceReviewDto getInvoiceReview(InvoiceId id, String username) throws InvoiceNotFoundException {
        OwnInvoice own = ownInvoice(id, username);
        EventBooking booking = own.booking();
        Event event = eventRepository.findById(booking.getEventId()).orElseThrow();
        return new InvoiceReviewDto(
                invoiceMapper.toDto(own.invoice()),
                eventBookingMapper.toDto(booking,
                        customerRepository.findById(booking.getCustomerId()).orElse(null),
                        event.resolveDateOrPlaceholder(booking.getEventDateId()),
                        participantDtosOf(booking)),
                eventMapper.toDto(event,
                        eventCategoryRepository.findById(event.getEventCategoryId()).orElse(null),
                        eventOrganizerRepository.findById(event.getEventOrganizerId()).orElse(null)));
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

    @Override
    @Transactional(rollbackFor = Exception.class)
    public InvoiceDto requestChanges(InvoiceId id, InvoiceForm form, String username)
            throws InvoiceNotFoundException, InvoiceNotEditableException {
        Invoice invoice = ownInvoice(id, username).invoice();
        applyChanges(invoice, form);
        return invoiceMapper.toDto(invoiceRepository.save(invoice));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public InvoiceDto confirm(InvoiceId id, String username) throws InvoiceNotFoundException, InvoiceNotEditableException {
        Invoice invoice = ownInvoice(id, username).invoice();
        invoice.confirm();
        return invoiceMapper.toDto(invoiceRepository.save(invoice));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public InvoiceDto confirm(InvoiceId id, InvoiceForm form, String username)
            throws InvoiceNotFoundException, InvoiceNotEditableException {
        Invoice invoice = ownInvoice(id, username).invoice();
        applyChanges(invoice, form);
        invoice.confirm();
        return invoiceMapper.toDto(invoiceRepository.save(invoice));
    }

    private void applyChanges(Invoice invoice, InvoiceForm form) throws InvoiceNotEditableException {
        invoice.requestChanges(
                ContactInfoBuilder.contactInfo()
                        .name(form.getName().trim())
                        .address(form.getAddress().trim())
                        .email(form.getEmail().trim())
                        .build(),
                form.getPaymentMethod());
    }

    private Customer currentCustomer(String username) throws CustomerNotFoundException {
        return customerRepository.findById(account(username).requireCustomerId())
                .orElseThrow(CustomerNotFoundException::new);
    }

    private record OwnInvoice(Invoice invoice, EventBooking booking) {
    }

    private OwnInvoice ownInvoice(InvoiceId id, String username) throws InvoiceNotFoundException {
        Invoice invoice = invoiceRepository.findById(id).orElseThrow(InvoiceNotFoundException::new);
        CustomerId customerId = account(username).getCustomerId();
        if (customerId == null || invoice.getBookingId() == null) {
            throw new InvoiceNotFoundException();
        }
        EventBooking booking = eventBookingRepository.findById(invoice.getBookingId())
                .filter(b -> b.belongsTo(customerId))
                .orElseThrow(InvoiceNotFoundException::new);
        return new OwnInvoice(invoice, booking);
    }

    private UserAccount account(String username) {
        return userAccountRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("No account for logged-in user " + username));
    }
}