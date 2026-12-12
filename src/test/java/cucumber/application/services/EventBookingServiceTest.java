package cucumber.application.services;

import at.fhv.eventmangement.application.dto.EventBookingDto;
import at.fhv.eventmangement.application.form.EventBookingForm;
import at.fhv.eventmangement.application.mappers.EventBookingMapper;
import at.fhv.eventmangement.application.services.impl.BookingNumberGenerator;
import at.fhv.eventmangement.application.services.impl.NotificationService;
import at.fhv.eventmangement.application.services.impl.EventBookingServiceImpl;
import at.fhv.eventmangement.domain.exceptions.CustomerNotFoundException;
import at.fhv.eventmangement.domain.exceptions.NotEnoughPlacesException;
import at.fhv.eventmangement.domain.model.*;
import at.fhv.eventmangement.domain.repositories.EventBookingRepository;
import at.fhv.eventmangement.domain.repositories.EventDateRepository;
import at.fhv.eventmangement.domain.repositories.InvoiceRepository;
import at.fhv.eventmangement.domain.repositories.UserAccountRepository;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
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

public class EventBookingServiceTest {

    private final EventDateRepository eventDateRepository = mock(EventDateRepository.class);
    private final EventBookingRepository eventBookingRepository = mock(EventBookingRepository.class);
    private final UserAccountRepository userAccountRepository = mock(UserAccountRepository.class);
    private final InvoiceRepository invoiceRepository = mock(InvoiceRepository.class);
    private final BookingNumberGenerator bookingNumberGenerator = mock(BookingNumberGenerator.class);
    private final EventBookingMapper eventBookingMapper = mock(EventBookingMapper.class);
    private final NotificationService notificationService = mock(NotificationService.class);

    private final EventBookingServiceImpl service = new EventBookingServiceImpl(
            eventDateRepository, eventBookingRepository, userAccountRepository, invoiceRepository,
            bookingNumberGenerator, eventBookingMapper, notificationService);

    private final UUID eventId = UUID.randomUUID();
    private final UUID dateId = UUID.randomUUID();
    private final UUID savedBookingId = UUID.randomUUID();

    private final Map<String, Customer> customers = new LinkedHashMap<>();
    private final Map<String, EventBooking> bookings = new LinkedHashMap<>();
    private final Map<String, EventBookingDto> dtos = new LinkedHashMap<>();

    private String username = "anna";
    private List<EventBookingDto> myBookings;
    private Optional<EventBookingDto> found;
    private Exception error;

    {
        when(eventBookingRepository.save(any(EventBooking.class))).thenAnswer(inv -> {
            EventBooking booking = inv.getArgument(0);
            booking.setId(savedBookingId);
            return booking;
        });
    }

    // Given

    @Given("an active event {string} costs {bigdecimal} per place and has room for {int} participants")
    public void anActiveEvent(String name, BigDecimal price, int maxParticipants) {
        Event event = Event.builder()
                .id(eventId)
                .name(name)
                .price(price)
                .maxParticipants(maxParticipants)
                .eventStatus(EventStatus.ACTIVE)
                .build();
        EventDate eventDate = EventDate.builder()
                .id(dateId)
                .event(event)
                .startTime(LocalDateTime.of(2027, 5, 1, 9, 0))
                .endTime(LocalDateTime.of(2027, 5, 1, 17, 0))
                .build();
        when(eventDateRepository.findById(dateId)).thenReturn(Optional.of(eventDate));
    }

    @Given("the next booking number is {string}")
    public void theNextBookingNumber(String number) {
        when(bookingNumberGenerator.next()).thenReturn(number);
    }

    @Given("{int} places of the event are already booked")
    public void placesAlreadyBooked(int booked) {
        when(eventBookingRepository.sumBookedPlaces(dateId)).thenReturn(booked);
    }

    @Given("I am logged in as {string}, linked to the customer {string}")
    public void loggedInAndLinked(String user, String customerName) {
        loggedIn(user, customer(customerName));
    }

    @Given("I am logged in as {string} without a linked customer")
    public void loggedInWithoutCustomer(String user) {
        loggedIn(user, null);
    }

    @Given("a booking {string} of the customer {string} exists")
    public void aBookingExists(String number, String customerName) {
        addBooking(number, customer(customerName), null, null);
    }

    @Given("{string} has these bookings")
    public void hasTheseBookings(String customerName, DataTable table) {
        LocalDateTime now = LocalDateTime.now();
        for (Map<String, String> row : table.asMaps()) {
            LocalDateTime start = now.plusDays(Long.parseLong(row.get("days from now")));
            EventDate date = EventDate.builder().startTime(start).endTime(start.plusHours(3)).build();
            addBooking(row.get("number"), customer(customerName), date,
                    EventBookingStatus.valueOf(row.get("status")));
        }
    }

    // When

    @When("I book {int} places on the event")
    public void iBook(int places) {
        EventBookingForm form = EventBookingForm.builder()
                .eventDateId(dateId)
                .eventBookingType(EventBookingType.GROUP)
                .places(places)
                .paymentMethod(PaymentMethod.CARD)
                .build();
        run(() -> service.book(eventId, form, username));
    }

    @When("I ask for my bookings")
    public void iAskForMyBookings() {
        run(() -> myBookings = service.getBookingsForCurrentCustomer(username));
    }

    @When("I look up the booking {string}")
    public void iLookUpTheBooking(String number) {
        run(() -> found = service.getBookingByNumber(number, username));
    }

    @When("I ask for my next booking")
    public void iAskForMyNextBooking() {
        run(() -> found = service.getNextBookingForCurrentCustomer(username));
    }

    // Then: booking

    @Then("the saved booking belongs to the customer {string}")
    public void savedBookingBelongsTo(String customerName) {
        assertThat(savedBooking().getCustomer()).isSameAs(customers.get(customerName));
    }

    @Then("the saved booking has number {string}")
    public void savedBookingHasNumber(String number) {
        assertThat(savedBooking().getBookingNumber()).isEqualTo(number);
    }

    @Then("the saved booking has {int} places at a price of {bigdecimal}")
    public void savedBookingHasPlacesAndPrice(int places, BigDecimal price) {
        assertThat(savedBooking().getPlaces()).isEqualTo(places);
        assertThat(savedBooking().getPrice()).isEqualByComparingTo(price);
    }

    @Then("the saved booking is confirmed")
    public void savedBookingIsConfirmed() {
        assertThat(savedBooking().getEventBookingStatus()).isEqualTo(EventBookingStatus.CONFIRMED);
    }

    // Then: invoice and confirmation

    @Then("an interim invoice is saved for the booking")
    public void interimInvoiceSaved() {
        assertThat(savedInvoice().getBookingId()).isEqualTo(savedBookingId);
        assertThat(savedInvoice().getInvoiceStatus()).isEqualTo(InvoiceStatus.INTERM);
    }

    @Then("the invoice is addressed to {string}")
    public void invoiceAddressedTo(String name) {
        assertThat(savedInvoice().getContactInfo().getName()).isEqualTo(name);
    }

    @Then("the invoice has one item with quantity {int}")
    public void invoiceHasOneItem(int quantity) {
        assertThat(savedInvoice().getItems()).singleElement()
                .satisfies(item -> assertThat(item.getQuantity()).isEqualTo(quantity));
    }

    @Then("the invoice gross total is {bigdecimal}")
    public void invoiceGrossTotal(BigDecimal total) {
        assertThat(savedInvoice().getGrossTotal()).isEqualByComparingTo(total);
    }

    @Then("a booking confirmation is sent to the customer")
    public void confirmationSent() {
        assertNoError();
        verify(notificationService).notifyBookingConfirmed(any(Customer.class), any(EventBooking.class));
    }

    // Then: rejections

    @Then("the booking is rejected with the message {string}")
    public void rejectedWithMessage(String message) {
        assertThat(error).isInstanceOf(CustomerNotFoundException.class).hasMessage(message);
    }

    @Then("the booking is rejected because not enough places are left")
    public void rejectedNotEnoughPlaces() {
        assertThat(error).isInstanceOf(NotEnoughPlacesException.class);
    }

    @Then("no booking, invoice or confirmation is saved")
    public void nothingSaved() {
        verify(eventBookingRepository, never()).save(any());
        verify(invoiceRepository, never()).save(any());
        verify(notificationService, never()).notifyBookingConfirmed(any(), any());
    }

    @Then("the user account is not looked up")
    public void accountNotLookedUp() {
        verify(userAccountRepository, never()).findByUsername(any());
    }

    // Then: reading bookings

    @Then("my bookings contain exactly {string}")
    public void myBookingsContain(String number) {
        assertNoError();
        assertThat(myBookings).containsExactly(dtos.get(number));
    }

    @Then("the lookup returns the booking {string}")
    public void lookupReturns(String number) {
        assertNoError();
        assertThat(found).contains(dtos.get(number));
    }

    @Then("the lookup finds nothing")
    public void lookupFindsNothing() {
        assertNoError();
        assertThat(found).isEmpty();
    }

    @Then("no booking data is prepared for display")
    public void noDataPrepared() {
        verify(eventBookingMapper, never()).toDto(any(EventBooking.class));
    }

    @Then("my next booking is {string}")
    public void nextBookingIs(String number) {
        assertNoError();
        assertThat(found).contains(dtos.get(number));
    }

    @Then("I have no next booking")
    public void noNextBooking() {
        assertNoError();
        assertThat(found).isEmpty();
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
        assertThat(error).as("the action should have succeeded").isNull();
    }

    private Customer customer(String name) {
        return customers.computeIfAbsent(name, n -> Customer.builder()
                .id(UUID.randomUUID())
                .contactInfo(new ContactInfo(n, "Street 1", n.toLowerCase() + "@test.com"))
                .build());
    }

    private void loggedIn(String user, Customer linkedCustomer) {
        this.username = user;
        when(userAccountRepository.findByUsername(user)).thenReturn(Optional.of(UserAccount.builder()
                .username(user)
                .enabled(true)
                .customer(linkedCustomer)
                .build()));
    }

    private void addBooking(String number, Customer customer, EventDate date, EventBookingStatus status) {
        EventBooking booking = EventBooking.builder()
                .bookingNumber(number)
                .customer(customer)
                .eventDate(date)
                .eventBookingStatus(status)
                .build();
        EventBookingDto dto = mock(EventBookingDto.class);
        bookings.put(number, booking);
        dtos.put(number, dto);
        when(eventBookingMapper.toDto(booking)).thenReturn(dto);
        when(eventBookingRepository.findByBookingNumber(number)).thenReturn(Optional.of(booking));
        when(eventBookingRepository.findByCustomerId(customer.getId())).thenReturn(
                bookings.values().stream().filter(b -> b.getCustomer() == customer).toList());
    }

    private EventBooking savedBooking() {
        assertNoError();
        ArgumentCaptor<EventBooking> captor = ArgumentCaptor.forClass(EventBooking.class);
        verify(eventBookingRepository).save(captor.capture());
        return captor.getValue();
    }

    private Invoice savedInvoice() {
        assertNoError();
        ArgumentCaptor<Invoice> captor = ArgumentCaptor.forClass(Invoice.class);
        verify(invoiceRepository).save(captor.capture());
        return captor.getValue();
    }
}