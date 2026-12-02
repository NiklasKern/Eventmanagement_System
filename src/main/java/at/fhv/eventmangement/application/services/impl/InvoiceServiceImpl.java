package at.fhv.eventmangement.application.services.impl;

import at.fhv.eventmangement.domain.IDs.InvoiceId;
import at.fhv.eventmangement.domain.IDs.EventId;
import at.fhv.eventmangement.domain.IDs.EventBookingId;
import at.fhv.eventmangement.application.dto.InvoiceDto;
import at.fhv.eventmangement.application.dto.InvoiceReviewDto;
import at.fhv.eventmangement.application.form.EventBookingForm;
import at.fhv.eventmangement.application.form.InvoiceForm;
import at.fhv.eventmangement.application.mappers.EventBookingMapper;
import at.fhv.eventmangement.application.mappers.EventMapper;
import at.fhv.eventmangement.application.mappers.InvoiceMapper;
import at.fhv.eventmangement.application.services.InvoiceService;
import at.fhv.eventmangement.domain.exceptions.CustomerNotFoundException;
import at.fhv.eventmangement.domain.exceptions.EventNotFoundException;
import at.fhv.eventmangement.domain.exceptions.InvoiceNotEditableException;
import at.fhv.eventmangement.domain.exceptions.InvoiceNotFoundException;
import at.fhv.eventmangement.domain.model.*;
import at.fhv.eventmangement.domain.repositories.EventBookingRepository;
import at.fhv.eventmangement.domain.repositories.EventRepository;
import at.fhv.eventmangement.domain.repositories.InvoiceRepository;
import at.fhv.eventmangement.domain.repositories.UserAccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class InvoiceServiceImpl implements InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final EventRepository eventRepository;
    private final EventBookingRepository eventBookingRepository;
    private final UserAccountRepository userAccountRepository;
    private final InvoiceMapper invoiceMapper;
    private final EventBookingMapper eventBookingMapper;
    private final EventMapper eventMapper;

    public InvoiceServiceImpl(InvoiceRepository invoiceRepository, EventRepository eventRepository,
                              EventBookingRepository eventBookingRepository, UserAccountRepository userAccountRepository,
                              InvoiceMapper invoiceMapper, EventBookingMapper eventBookingMapper, EventMapper eventMapper) {
        this.invoiceRepository = invoiceRepository;
        this.eventRepository = eventRepository;
        this.eventBookingRepository = eventBookingRepository;
        this.userAccountRepository = userAccountRepository;
        this.invoiceMapper = invoiceMapper;
        this.eventBookingMapper = eventBookingMapper;
        this.eventMapper = eventMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public InvoiceDto previewInvoice(EventId eventId, EventBookingForm form, String username)
            throws EventNotFoundException, CustomerNotFoundException {

        Event event = eventRepository.findById(eventId).orElseThrow(EventNotFoundException::new);
        Customer customer = currentCustomer(username);

        int places = form.getEventBookingType() == EventBookingType.GROUP
                && form.getPlaces() != null && form.getPlaces() > 0 ? form.getPlaces() : 1;

        EventDate date = event.getEventDates().stream()
                .filter(d -> d.getId() != null && d.getId().id().equals(form.getEventDateId()))
                .findFirst()
                .orElseGet(() -> EventDate.create());
        date.setEvent(event);

        EventBooking booking = EventBooking.create()
                .setCustomer(customer)
                .setEventDate(date)
                .setEventBookingType(form.getEventBookingType())
                .setPlaces(places)
                .setPaymentMethod(form.getPaymentMethod());

        return invoiceMapper.toDto(Invoice.createInterimFor(booking));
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
        return new InvoiceReviewDto(
                invoiceMapper.toDto(own.invoice()),
                eventBookingMapper.toDto(own.booking()),
                eventMapper.toDto(own.booking().getEventDate().getEvent()));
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
                ContactInfo.create()
                        .setName(form.getName().trim())
                        .setAddress(form.getAddress().trim())
                        .setEmail(form.getEmail().trim()),
                form.getPaymentMethod());
    }

    private Customer currentCustomer(String username) throws CustomerNotFoundException {
        UserAccount account = account(username);
        if (account.getCustomer() == null) {
            throw new CustomerNotFoundException("Your account is not linked to a customer");
        }
        return account.getCustomer();
    }

    private record OwnInvoice(Invoice invoice, EventBooking booking) {
    }

    private OwnInvoice ownInvoice(InvoiceId id, String username) throws InvoiceNotFoundException {
        Invoice invoice = invoiceRepository.findById(id).orElseThrow(InvoiceNotFoundException::new);
        Customer customer = account(username).getCustomer();
        if (customer == null || invoice.getBookingId() == null) {
            throw new InvoiceNotFoundException();
        }
        EventBooking booking = eventBookingRepository.findById(invoice.getBookingId())
                .filter(b -> b.getCustomer() != null && customer.getId().equals(b.getCustomer().getId()))
                .orElseThrow(InvoiceNotFoundException::new);
        return new OwnInvoice(invoice, booking);
    }

    private UserAccount account(String username) {
        return userAccountRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("No account for logged-in user " + username));
    }
}