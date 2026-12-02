package at.fhv.eventmangement.application.services.impl;

import at.fhv.eventmangement.application.dto.EventBookingDto;
import at.fhv.eventmangement.application.dto.EventDto;
import at.fhv.eventmangement.application.dto.InvoiceDto;
import at.fhv.eventmangement.application.dto.InvoiceReviewDto;
import at.fhv.eventmangement.application.form.EventBookingForm;
import at.fhv.eventmangement.application.form.InvoiceForm;
import at.fhv.eventmangement.application.mappers.*;
import at.fhv.eventmangement.domain.IDs.*;
import at.fhv.eventmangement.domain.exceptions.CustomerNotFoundException;
import at.fhv.eventmangement.domain.exceptions.EventNotFoundException;
import at.fhv.eventmangement.domain.exceptions.InvoiceNotEditableException;
import at.fhv.eventmangement.domain.exceptions.InvoiceNotFoundException;
import at.fhv.eventmangement.domain.model.*;
import at.fhv.eventmangement.domain.repositories.EventBookingRepository;
import at.fhv.eventmangement.domain.repositories.EventRepository;
import at.fhv.eventmangement.domain.repositories.InvoiceRepository;
import at.fhv.eventmangement.domain.repositories.UserAccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InvoiceServiceImplTest {

    @Mock
    private InvoiceRepository invoiceRepository;
    @Mock
    private EventRepository eventRepository;
    @Mock
    private EventBookingRepository eventBookingRepository;
    @Mock
    private UserAccountRepository userAccountRepository;
    @Mock
    private EventBookingMapper eventBookingMapper;
    @Mock
    private EventMapper eventMapper;

    private InvoiceServiceImpl invoiceService;

    private final EventId eventId = new EventId(UUID.randomUUID());
    private final EventDateId dateId = new EventDateId(UUID.randomUUID());
    private Event event;
    private final Customer anna = Customer.create()
            .setId(new CustomerId(UUID.randomUUID()))
            .setContactInfo(new ContactInfo("Anna", "Street 1", "anna@example.com"));
    private final Customer bernd = Customer.create()
            .setId(new CustomerId(UUID.randomUUID()))
            .setContactInfo(new ContactInfo("Bernd", "Street 2", "bernd@example.com"));

    @BeforeEach
    void setUp() {
        InvoiceMapperImpl invoiceMapper = new InvoiceMapperImpl();
        ReflectionTestUtils.setField(invoiceMapper, "contactInfoMapper", new ContactInfoMapperImpl());
        invoiceService = new InvoiceServiceImpl(invoiceRepository, eventRepository, eventBookingRepository,
                userAccountRepository, invoiceMapper, eventBookingMapper, eventMapper);

        EventDate date = EventDate.create()
                .setId(dateId)
                .setStartTime(LocalDateTime.of(2027, 5, 1, 9, 0))
                .setEndTime(LocalDateTime.of(2027, 5, 1, 17, 0));
        event = Event.create()
                .setId(eventId)
                .setName("Summer Hike")
                .setPrice(new BigDecimal("150.00"))
                .setEventDates(List.of(date));
    }

    private void eventAndCustomerExist() {
        when(eventRepository.findById(eventId)).thenReturn(Optional.of(event));
        loggedIn(Customer.create()
                .setContactInfo(new ContactInfo("Anna", "Street 1", "anna@example.com")));
    }

    // The account of the logged-in user "anna", linked to the given customer (or none)
    private void loggedIn(Customer linkedCustomer) {
        when(userAccountRepository.findByUsername("anna")).thenReturn(Optional.of(UserAccount.create()
                .setUsername("anna").setEnabled(true).setCustomer(linkedCustomer)));
    }

    private Invoice interimInvoice(InvoiceId id) {
        return Invoice.createInterim(PaymentMethod.CARD, List.of(InvoiceItem.withStandardVat("Hike", 2, new BigDecimal("100.00"))))
                .setId(id)
                .setBookingId(new EventBookingId(UUID.randomUUID()))
                .setContactInfo(new ContactInfo("Anna", "Street 1", "anna@example.com"));
    }

    private Invoice invoiceOf(Customer bookingCustomer, InvoiceId id) {
        Invoice invoice = interimInvoice(id);
        when(invoiceRepository.findById(id)).thenReturn(Optional.of(invoice));
        loggedIn(anna);
        when(eventBookingRepository.findById(invoice.getBookingId())).thenReturn(Optional.of(EventBooking.create()
                .setId(invoice.getBookingId())
                .setCustomer(bookingCustomer)
                .setEventDate(EventDate.create().setEvent(event))));
        return invoice;
    }

    private void savingWorks() {
        when(invoiceRepository.save(any(Invoice.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private InvoiceForm changeForm() {
        return InvoiceForm.builder()
                .name(" Firma GmbH ").address("Hauptplatz 1").email("office@firma.at")
                .paymentMethod(PaymentMethod.CARD).build();
    }

    @Test
    void preview_groupBooking_calculatesTotalsForAllPlaces() throws Exception {
        eventAndCustomerExist();
        EventBookingForm form = EventBookingForm.builder()
                .eventDateId(dateId.id()).eventBookingType(EventBookingType.GROUP).places(3)
                .paymentMethod(PaymentMethod.CARD).build();

        InvoiceDto preview = invoiceService.previewInvoice(eventId, form, "anna");

        assertThat(preview.id()).isNull();
        assertThat(preview.invoiceStatus()).isEqualTo(InvoiceStatus.INTERM);
        assertThat(preview.paymentMethod()).isEqualTo(PaymentMethod.CARD);
        assertThat(preview.contactInfo().name()).isEqualTo("Anna");
        assertThat(preview.items()).singleElement().satisfies(item -> {
            assertThat(item.quantity()).isEqualTo(3);
            assertThat(item.vatRate()).isEqualTo(20);
            assertThat(item.description()).isEqualTo("Summer Hike (01.05.2027, 09:00 – 01.05.2027, 17:00)");
        });
        assertThat(preview.netTotal()).isEqualByComparingTo("450.00");
        assertThat(preview.vatTotal()).isEqualByComparingTo("90.00");
        assertThat(preview.grossTotal()).isEqualByComparingTo("540.00");
        assertThat(preview.advancePayment()).isEqualByComparingTo("162.00");
        assertThat(preview.remainingAmount()).isEqualByComparingTo("378.00");
        verify(invoiceRepository, never()).save(any());
    }

    @Test
    void preview_nonGroupBooking_ignoresPlacesAndWorksWithoutDate() throws Exception {
        eventAndCustomerExist();
        EventBookingForm form = EventBookingForm.builder()
                .eventBookingType(EventBookingType.INDIVIDUAL).places(7).build();

        InvoiceDto preview = invoiceService.previewInvoice(eventId, form, "anna");

        assertThat(preview.items()).singleElement().satisfies(item -> {
            assertThat(item.quantity()).isEqualTo(1);
            assertThat(item.description()).isEqualTo("Summer Hike");
        });
        assertThat(preview.grossTotal()).isEqualByComparingTo("180.00");
    }

    @Test
    void preview_unknownEvent_throws() {
        EventId unknown = new EventId(UUID.randomUUID());
        when(eventRepository.findById(unknown)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> invoiceService.previewInvoice(unknown, new EventBookingForm(), "anna"))
                .isInstanceOf(EventNotFoundException.class);
    }

    @Test
    void preview_accountWithoutCustomer_throws() {
        when(eventRepository.findById(eventId)).thenReturn(Optional.of(event));
        loggedIn(null);

        assertThatThrownBy(() -> invoiceService.previewInvoice(eventId, new EventBookingForm(), "anna"))
                .isInstanceOf(CustomerNotFoundException.class)
                .hasMessage("Your account is not linked to a customer");
    }

    @Test
    void getInvoice_ownInvoice_returnsDtoWithTotals() throws Exception {
        InvoiceId id = new InvoiceId(UUID.randomUUID());
        invoiceOf(anna, id);

        InvoiceDto dto = invoiceService.getInvoice(id, "anna");

        assertThat(dto.id()).isEqualTo(id);
        assertThat(dto.grossTotal()).isEqualByComparingTo("240.00");
        assertThat(dto.editable()).isTrue();
    }

    @Test
    void getInvoice_unknownId_throws() {
        InvoiceId id = new InvoiceId(UUID.randomUUID());
        when(invoiceRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> invoiceService.getInvoice(id, "anna")).isInstanceOf(InvoiceNotFoundException.class);
    }

    @Test
    void getInvoice_invoiceOfAnotherCustomer_isNotFound() {
        InvoiceId id = new InvoiceId(UUID.randomUUID());
        invoiceOf(bernd, id);

        assertThatThrownBy(() -> invoiceService.getInvoice(id, "anna")).isInstanceOf(InvoiceNotFoundException.class);
    }

    @Test
    void getInvoice_accountWithoutCustomer_isNotFound() {
        InvoiceId id = new InvoiceId(UUID.randomUUID());
        when(invoiceRepository.findById(id)).thenReturn(Optional.of(interimInvoice(id)));
        loggedIn(null);

        assertThatThrownBy(() -> invoiceService.getInvoice(id, "anna")).isInstanceOf(InvoiceNotFoundException.class);
        verify(eventBookingRepository, never()).findById(any());
    }

    @Test
    void getInvoiceForBooking_findsByBookingId() throws Exception {
        EventBookingId bookingId = new EventBookingId(UUID.randomUUID());
        when(invoiceRepository.findByBookingId(bookingId)).thenReturn(Optional.of(interimInvoice(new InvoiceId(UUID.randomUUID()))));

        assertThat(invoiceService.getInvoiceForBooking(bookingId).invoiceStatus()).isEqualTo(InvoiceStatus.INTERM);
    }

    @Test
    void getInvoiceForBooking_missing_throws() {
        EventBookingId bookingId = new EventBookingId(UUID.randomUUID());
        when(invoiceRepository.findByBookingId(bookingId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> invoiceService.getInvoiceForBooking(bookingId))
                .isInstanceOf(InvoiceNotFoundException.class);
    }

    @Test
    void getInvoiceReview_containsInvoiceBookingAndEvent() throws Exception {
        InvoiceId id = new InvoiceId(UUID.randomUUID());
        invoiceOf(anna, id);
        EventBookingDto bookingDto = mock(EventBookingDto.class);
        EventDto eventDto = mock(EventDto.class);
        when(eventBookingMapper.toDto(any(EventBooking.class))).thenReturn(bookingDto);
        when(eventMapper.toDto(event)).thenReturn(eventDto);

        InvoiceReviewDto review = invoiceService.getInvoiceReview(id, "anna");

        assertThat(review.invoice().id()).isEqualTo(id);
        assertThat(review.booking()).isSameAs(bookingDto);
        assertThat(review.event()).isSameAs(eventDto);
    }

    @Test
    void getInvoiceReview_bookingMissing_throws() {
        InvoiceId id = new InvoiceId(UUID.randomUUID());
        Invoice invoice = interimInvoice(id);
        when(invoiceRepository.findById(id)).thenReturn(Optional.of(invoice));
        loggedIn(anna);
        when(eventBookingRepository.findById(invoice.getBookingId())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> invoiceService.getInvoiceReview(id, "anna"))
                .isInstanceOf(InvoiceNotFoundException.class);
    }

    @Test
    void getInvoiceReview_invoiceOfAnotherCustomer_isNotFound() {
        InvoiceId id = new InvoiceId(UUID.randomUUID());
        invoiceOf(bernd, id);

        assertThatThrownBy(() -> invoiceService.getInvoiceReview(id, "anna"))
                .isInstanceOf(InvoiceNotFoundException.class);
        verify(eventBookingMapper, never()).toDto(any(EventBooking.class));
    }

    @Test
    void requestChanges_changesAddressAndPayment_keepsPricesFromBooking() throws Exception {
        InvoiceId id = new InvoiceId(UUID.randomUUID());
        invoiceOf(anna, id);
        savingWorks();

        InvoiceDto dto = invoiceService.requestChanges(id, changeForm(), "anna");

        ArgumentCaptor<Invoice> saved = ArgumentCaptor.forClass(Invoice.class);
        verify(invoiceRepository).save(saved.capture());
        assertThat(saved.getValue().getContactInfo().getName()).isEqualTo("Firma GmbH");
        assertThat(saved.getValue().getPaymentMethod()).isEqualTo(PaymentMethod.CARD);
        assertThat(saved.getValue().getItems()).singleElement().satisfies(item -> {
            assertThat(item.getQuantity()).isEqualTo(2);
            assertThat(item.getUnitPrice()).isEqualByComparingTo("100.00");
        });
        assertThat(dto.grossTotal()).isEqualByComparingTo("240.00");
        assertThat(dto.advancePayment()).isEqualByComparingTo("72.00");
    }

    @Test
    void requestChanges_invoiceOfAnotherCustomer_isNotFoundAndNotSaved() {
        InvoiceId id = new InvoiceId(UUID.randomUUID());
        invoiceOf(bernd, id);

        assertThatThrownBy(() -> invoiceService.requestChanges(id, changeForm(), "anna"))
                .isInstanceOf(InvoiceNotFoundException.class);
        verify(invoiceRepository, never()).save(any());
    }

    @Test
    void requestChanges_finalInvoice_throwsAndDoesNotSave() throws Exception {
        InvoiceId id = new InvoiceId(UUID.randomUUID());
        invoiceOf(anna, id).confirm();

        assertThatThrownBy(() -> invoiceService.requestChanges(id, changeForm(), "anna"))
                .isInstanceOf(InvoiceNotEditableException.class);
        verify(invoiceRepository, never()).save(any());
    }

    @Test
    void confirm_savesFinalInvoice() throws Exception {
        InvoiceId id = new InvoiceId(UUID.randomUUID());
        invoiceOf(anna, id);
        savingWorks();

        InvoiceDto dto = invoiceService.confirm(id, "anna");

        assertThat(dto.invoiceStatus()).isEqualTo(InvoiceStatus.FINAL);
        assertThat(dto.editable()).isFalse();
    }

    @Test
    void confirm_invoiceOfAnotherCustomer_isNotFoundAndNotSaved() {
        InvoiceId id = new InvoiceId(UUID.randomUUID());
        invoiceOf(bernd, id);

        assertThatThrownBy(() -> invoiceService.confirm(id, "anna")).isInstanceOf(InvoiceNotFoundException.class);
        verify(invoiceRepository, never()).save(any());
    }

    @Test
    void confirmWithChanges_savesChangesAndFinalInvoiceInOneSave() throws Exception {
        InvoiceId id = new InvoiceId(UUID.randomUUID());
        invoiceOf(anna, id);
        savingWorks();

        InvoiceDto dto = invoiceService.confirm(id, changeForm(), "anna");

        verify(invoiceRepository).save(any(Invoice.class));
        assertThat(dto.invoiceStatus()).isEqualTo(InvoiceStatus.FINAL);
        assertThat(dto.contactInfo().name()).isEqualTo("Firma GmbH");
        assertThat(dto.grossTotal()).isEqualByComparingTo("240.00");
    }

    @Test
    void confirmWithChanges_invoiceOfAnotherCustomer_isNotFoundAndNotSaved() {
        InvoiceId id = new InvoiceId(UUID.randomUUID());
        invoiceOf(bernd, id);

        assertThatThrownBy(() -> invoiceService.confirm(id, changeForm(), "anna"))
                .isInstanceOf(InvoiceNotFoundException.class);
        verify(invoiceRepository, never()).save(any());
    }

    @Test
    void confirmWithChanges_finalInvoice_throwsAndDoesNotSave() throws Exception {
        InvoiceId id = new InvoiceId(UUID.randomUUID());
        invoiceOf(anna, id).confirm();

        assertThatThrownBy(() -> invoiceService.confirm(id, changeForm(), "anna"))
                .isInstanceOf(InvoiceNotEditableException.class);
        verify(invoiceRepository, never()).save(any());
    }

    @Test
    void confirm_unknownInvoice_throws() {
        InvoiceId id = new InvoiceId(UUID.randomUUID());
        when(invoiceRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> invoiceService.confirm(id, "anna")).isInstanceOf(InvoiceNotFoundException.class);
    }

    @Test
    void toForm_prefillsCurrentValues() {
        InvoiceMapper mapper = new InvoiceMapperImpl();
        ReflectionTestUtils.setField(mapper, "contactInfoMapper", new ContactInfoMapperImpl());

        InvoiceForm form = mapper.toForm(mapper.toDto(interimInvoice(new InvoiceId(UUID.randomUUID()))));

        assertThat(form.getName()).isEqualTo("Anna");
        assertThat(form.getEmail()).isEqualTo("anna@example.com");
        assertThat(form.getPaymentMethod()).isEqualTo(PaymentMethod.CARD);
    }
}