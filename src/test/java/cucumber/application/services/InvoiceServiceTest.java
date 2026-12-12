package cucumber.application.services;

import at.fhv.eventmangement.application.dto.EventBookingDto;
import at.fhv.eventmangement.application.dto.EventDto;
import at.fhv.eventmangement.application.dto.InvoiceDto;
import at.fhv.eventmangement.application.dto.InvoiceReviewDto;
import at.fhv.eventmangement.application.form.EventBookingForm;
import at.fhv.eventmangement.application.form.InvoiceForm;
import at.fhv.eventmangement.application.mappers.ContactInfoMapperImpl;
import at.fhv.eventmangement.application.mappers.EventBookingMapper;
import at.fhv.eventmangement.application.mappers.EventMapper;
import at.fhv.eventmangement.application.mappers.InvoiceMapper;
import at.fhv.eventmangement.application.mappers.InvoiceMapperImpl;
import at.fhv.eventmangement.application.services.impl.InvoiceServiceImpl;
import at.fhv.eventmangement.domain.model.*;
import at.fhv.eventmangement.domain.repositories.EventBookingRepository;
import at.fhv.eventmangement.domain.repositories.EventRepository;
import at.fhv.eventmangement.domain.repositories.InvoiceRepository;
import at.fhv.eventmangement.domain.repositories.UserAccountRepository;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class InvoiceServiceTest {

    private final InvoiceRepository invoiceRepository = mock(InvoiceRepository.class);
    private final EventRepository eventRepository = mock(EventRepository.class);
    private final EventBookingRepository eventBookingRepository = mock(EventBookingRepository.class);
    private final UserAccountRepository userAccountRepository = mock(UserAccountRepository.class);
    private final EventBookingMapper eventBookingMapper = mock(EventBookingMapper.class);
    private final EventMapper eventMapper = mock(EventMapper.class);
    private final EventBookingDto bookingDto = mock(EventBookingDto.class);
    private final EventDto eventDto = mock(EventDto.class);
    private final InvoiceMapper invoiceMapper = newInvoiceMapper();

    private final InvoiceServiceImpl service = new InvoiceServiceImpl(invoiceRepository, eventRepository,
            eventBookingRepository, userAccountRepository, invoiceMapper, eventBookingMapper, eventMapper);

    private final Map<String, Customer> customers = new HashMap<>();
    private final Map<String, Invoice> invoices = new HashMap<>();
    private final Map<String, UUID> invoiceIds = new HashMap<>();
    private final Map<String, UUID> bookingIds = new HashMap<>();

    private final UUID eventId = UUID.randomUUID();
    private final UUID dateId = UUID.randomUUID();
    private Event event;
    private InvoiceForm changeForm;
    private InvoiceDto dto;
    private InvoiceReviewDto review;
    private InvoiceForm prefilled;
    private Exception error;

    {
        when(invoiceRepository.save(any(Invoice.class))).thenAnswer(inv -> inv.getArgument(0));
        when(eventBookingMapper.toDto(any(EventBooking.class))).thenReturn(bookingDto);
        when(eventMapper.toDto(any(Event.class))).thenReturn(eventDto);
    }

    // Given: event and account

    @Given("the invoice event {string} costs {bigdecimal} and has one date on 1 May 2027 from 09:00 to 17:00")
    public void invoiceEvent(String name, BigDecimal price) {
        EventDate date = EventDate.builder()
                .id(dateId)
                .startTime(LocalDateTime.of(2027, 5, 1, 9, 0))
                .endTime(LocalDateTime.of(2027, 5, 1, 17, 0))
                .build();
        event = Event.builder()
                .id(eventId)
                .name(name)
                .price(price)
                .eventDates(List.of(date))
                .build();
        when(eventRepository.findById(eventId)).thenReturn(Optional.of(event));
    }

    @Given("the account {string} is linked to the customer {string}")
    public void accountLinked(String username, String customerName) {
        loggedIn(username, customer(customerName));
    }

    @Given("the account {string} is not linked to a customer")
    public void accountNotLinked(String username) {
        loggedIn(username, null);
    }

    // Given: invoices

    @Given("an interim invoice {string} exists")
    public void interimInvoiceExists(String name) {
        Invoice invoice = interimInvoice(name);
        when(invoiceRepository.findById(invoiceIds.get(name))).thenReturn(Optional.of(invoice));
    }

    @Given("an interim invoice {string} exists for a booking of the customer {string}")
    public void interimInvoiceForBooking(String name, String customerName) {
        Invoice invoice = interimInvoice(name);
        when(invoiceRepository.findById(invoiceIds.get(name))).thenReturn(Optional.of(invoice));
        when(eventBookingRepository.findById(invoice.getBookingId())).thenReturn(Optional.of(
                EventBooking.builder()
                        .id(invoice.getBookingId())
                        .customer(customer(customerName))
                        .eventDate(EventDate.builder().event(event).build())
                        .build()));
    }

    @Given("no invoice {string} exists")
    public void noInvoiceExists(String name) {
        UUID id = UUID.randomUUID();
        invoiceIds.put(name, id);
        when(invoiceRepository.findById(id)).thenReturn(Optional.empty());
    }

    @Given("the invoice {string} belongs to the booking {string}")
    public void invoiceBelongsToBooking(String invoiceName, String bookingName) {
        when(invoiceRepository.findByBookingId(bookingId(bookingName)))
                .thenReturn(Optional.of(invoices.get(invoiceName)));
    }

    @Given("no invoice exists for the booking {string}")
    public void noInvoiceForBooking(String bookingName) {
        when(invoiceRepository.findByBookingId(bookingId(bookingName))).thenReturn(Optional.empty());
    }

    @Given("the invoice {string} is already confirmed")
    public void invoiceAlreadyConfirmed(String name) throws Exception {
        invoices.get(name).confirm();
    }

    @Given("I want the invoice data changed to the name {string}, the address {string}, the email {string} and the payment method {string}")
    public void changeData(String name, String address, String email, String paymentMethod) {
        changeForm = InvoiceForm.builder()
                .name(name).address(address).email(email)
                .paymentMethod(PaymentMethod.valueOf(paymentMethod))
                .build();
    }

    // When: preview

    @When("I preview the invoice for {string} as a group booking of {int} places paying by card")
    public void previewGroup(String eventName, int places) {
        EventBookingForm form = EventBookingForm.builder()
                .eventDateId(dateId)
                .eventBookingType(EventBookingType.GROUP)
                .places(places)
                .paymentMethod(PaymentMethod.CARD)
                .build();
        run(() -> dto = service.previewInvoice(eventId, form, "anna"));
    }

    @When("I preview the invoice for {string} as an individual booking of {int} places without a date")
    public void previewIndividual(String eventName, int places) {
        EventBookingForm form = EventBookingForm.builder()
                .eventBookingType(EventBookingType.INDIVIDUAL)
                .places(places)
                .build();
        run(() -> dto = service.previewInvoice(eventId, form, "anna"));
    }

    @When("I preview the invoice for {string} with an empty booking form")
    public void previewEmptyForm(String eventName) {
        run(() -> dto = service.previewInvoice(eventId, new EventBookingForm(), "anna"));
    }

    @When("I preview the invoice for an unknown event with an empty booking form")
    public void previewUnknownEvent() {
        run(() -> dto = service.previewInvoice(UUID.randomUUID(), new EventBookingForm(), "anna"));
    }

    // When: opening, changing and confirming

    @When("I open the invoice {string}")
    public void openInvoice(String name) {
        run(() -> dto = service.getInvoice(invoiceId(name), "anna"));
    }

    @When("I open the invoice for the booking {string}")
    public void openInvoiceForBooking(String bookingName) {
        run(() -> dto = service.getInvoiceForBooking(bookingId(bookingName)));
    }

    @When("I open the review of the invoice {string}")
    public void openReview(String name) {
        run(() -> review = service.getInvoiceReview(invoiceId(name), "anna"));
    }

    @When("I request the changes for the invoice {string}")
    public void requestChanges(String name) {
        run(() -> dto = service.requestChanges(invoiceId(name), changeForm, "anna"));
    }

    @When("I confirm the invoice {string}")
    public void confirm(String name) {
        run(() -> dto = service.confirm(invoiceId(name), "anna"));
    }

    @When("I confirm the invoice {string} with the changes")
    public void confirmWithChanges(String name) {
        run(() -> dto = service.confirm(invoiceId(name), changeForm, "anna"));
    }

    @When("I prefill the invoice form from the invoice {string}")
    public void prefillForm(String name) {
        prefilled = invoiceMapper.toForm(invoiceMapper.toDto(invoices.get(name)));
    }

    // Then: the invoice that was returned

    @Then("the invoice has no id and is paid by card and billed to {string}")
    public void previewBasics(String customerName) {
        assertNoError();
        assertThat(dto.id()).isNull();
        assertThat(dto.paymentMethod()).isEqualTo(PaymentMethod.CARD);
        assertThat(dto.contactInfo().name()).isEqualTo(customerName);
    }

    @Then("the invoice status is {string}")
    public void invoiceStatusIs(String status) {
        assertNoError();
        assertThat(dto.invoiceStatus()).isEqualTo(InvoiceStatus.valueOf(status));
    }

    @Then("the invoice has one item with {int} place(s), a VAT rate of {int} percent and the description {string}")
    public void invoiceItem(int places, int vatRate, String description) {
        assertNoError();
        assertThat(dto.items()).singleElement().satisfies(item -> {
            assertThat(item.quantity()).isEqualTo(places);
            assertThat(item.vatRate()).isEqualTo(vatRate);
            assertThat(item.description()).isEqualTo(description);
        });
    }

    @Then("the invoice totals are net {bigdecimal}, VAT {bigdecimal}, gross {bigdecimal}, advance payment {bigdecimal} and remaining {bigdecimal}")
    public void invoiceTotals(BigDecimal net, BigDecimal vat, BigDecimal gross, BigDecimal advance, BigDecimal remaining) {
        assertNoError();
        assertThat(dto.netTotal()).isEqualByComparingTo(net);
        assertThat(dto.vatTotal()).isEqualByComparingTo(vat);
        assertThat(dto.grossTotal()).isEqualByComparingTo(gross);
        assertThat(dto.advancePayment()).isEqualByComparingTo(advance);
        assertThat(dto.remainingAmount()).isEqualByComparingTo(remaining);
    }

    @Then("the gross total is {bigdecimal}")
    public void grossTotalIs(BigDecimal gross) {
        assertNoError();
        assertThat(dto.grossTotal()).isEqualByComparingTo(gross);
    }

    @Then("the advance payment is {bigdecimal}")
    public void advancePaymentIs(BigDecimal advance) {
        assertNoError();
        assertThat(dto.advancePayment()).isEqualByComparingTo(advance);
    }

    @Then("the invoice is the invoice {string}")
    public void invoiceIsTheInvoice(String name) {
        assertNoError();
        assertThat(dto.id()).isEqualTo(invoiceId(name));
    }

    @Then("the invoice is editable")
    public void invoiceIsEditable() {
        assertNoError();
        assertThat(dto.editable()).isTrue();
    }

    @Then("the invoice is not editable")
    public void invoiceIsNotEditable() {
        assertNoError();
        assertThat(dto.editable()).isFalse();
    }

    @Then("the invoice is billed to {string}")
    public void invoiceBilledTo(String name) {
        assertNoError();
        assertThat(dto.contactInfo().name()).isEqualTo(name);
    }

    @Then("the review contains the invoice {string}, the booking DTO and the event DTO")
    public void reviewContains(String name) {
        assertNoError();
        assertThat(review.invoice().id()).isEqualTo(invoiceId(name));
        assertThat(review.booking()).isSameAs(bookingDto);
        assertThat(review.event()).isSameAs(eventDto);
    }

    // Then: what was saved

    @Then("the saved invoice is billed to {string} and paid by {string}")
    public void savedInvoiceBilledTo(String name, String paymentMethod) {
        Invoice saved = savedInvoice();
        assertThat(saved.getContactInfo().getName()).isEqualTo(name);
        assertThat(saved.getPaymentMethod()).isEqualTo(PaymentMethod.valueOf(paymentMethod));
    }

    @Then("the saved invoice keeps its single item of {int} place(s) at {bigdecimal} each")
    public void savedInvoiceItem(int places, BigDecimal unitPrice) {
        assertThat(savedInvoice().getItems()).singleElement().satisfies(item -> {
            assertThat(item.getQuantity()).isEqualTo(places);
            assertThat(item.getUnitPrice()).isEqualByComparingTo(unitPrice);
        });
    }

    @Then("the invoice is saved exactly once")
    public void invoiceSavedOnce() {
        assertNoError();
        verify(invoiceRepository).save(any(Invoice.class));
    }

    @Then("no invoice is saved")
    public void noInvoiceSaved() {
        verify(invoiceRepository, never()).save(any());
    }

    @Then("the booking is not looked up")
    public void bookingNotLookedUp() {
        verify(eventBookingRepository, never()).findById(any());
    }

    @Then("the booking DTO is not created")
    public void bookingDtoNotCreated() {
        verify(eventBookingMapper, never()).toDto(any(EventBooking.class));
    }

    // Then: rejections and the prefilled form

    @Then("the invoice request fails with {string}")
    public void requestFailsWith(String exceptionName) {
        assertThat(error).as("the request should have failed").isNotNull();
        assertThat(error.getClass().getSimpleName()).isEqualTo(exceptionName);
    }

    @Then("the invoice request fails with {string} and the message {string}")
    public void requestFailsWithMessage(String exceptionName, String message) {
        requestFailsWith(exceptionName);
        assertThat(error).hasMessage(message);
    }

    @Then("the form has the name {string}, the email {string} and the payment method {string}")
    public void formHas(String name, String email, String paymentMethod) {
        assertThat(prefilled.getName()).isEqualTo(name);
        assertThat(prefilled.getEmail()).isEqualTo(email);
        assertThat(prefilled.getPaymentMethod()).isEqualTo(PaymentMethod.valueOf(paymentMethod));
    }

    // Helpers

    private interface ThrowingAction {
        void run() throws Exception;
    }

    private void run(ThrowingAction action) {
        try {
            action.run();
        } catch (Exception e) {
            error = e;
        }
    }

    private void assertNoError() {
        assertThat(error).as("the request should have succeeded").isNull();
    }

    private static InvoiceMapper newInvoiceMapper() {
        InvoiceMapper mapper = new InvoiceMapperImpl();
        ReflectionTestUtils.setField(mapper, "contactInfoMapper", new ContactInfoMapperImpl());
        return mapper;
    }

    private void loggedIn(String username, Customer linkedCustomer) {
        when(userAccountRepository.findByUsername(username)).thenReturn(Optional.of(UserAccount.builder()
                .username(username).enabled(true).customer(linkedCustomer).build()));
    }

    private Customer customer(String name) {
        return customers.computeIfAbsent(name, n -> Customer.builder()
                .id(UUID.randomUUID())
                .contactInfo(new ContactInfo(n, "Street 1", n.toLowerCase() + "@example.com"))
                .build());
    }

    private Invoice interimInvoice(String name) {
        UUID id = UUID.randomUUID();
        Invoice invoice = Invoice.createInterim(PaymentMethod.CARD,
                        List.of(InvoiceItem.withStandardVat("Hike", 2, new BigDecimal("100.00"))))
                .setId(id)
                .setBookingId(UUID.randomUUID())
                .setContactInfo(new ContactInfo("Anna", "Street 1", "anna@example.com"));
        invoices.put(name, invoice);
        invoiceIds.put(name, id);
        return invoice;
    }

    private UUID invoiceId(String name) {
        return invoiceIds.get(name);
    }

    private UUID bookingId(String name) {
        return bookingIds.computeIfAbsent(name, n -> UUID.randomUUID());
    }

    private Invoice savedInvoice() {
        assertNoError();
        ArgumentCaptor<Invoice> captor = ArgumentCaptor.forClass(Invoice.class);
        verify(invoiceRepository).save(captor.capture());
        return captor.getValue();
    }
}