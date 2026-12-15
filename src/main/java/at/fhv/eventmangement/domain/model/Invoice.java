package at.fhv.eventmangement.domain.model;

import at.fhv.eventmangement.domain.IDs.EventBookingId;
import at.fhv.eventmangement.domain.IDs.InvoiceId;
import at.fhv.eventmangement.domain.exceptions.InvoiceNotEditableException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import org.jilt.Builder;

public class Invoice {
    public static final BigDecimal ADVANCE_PAYMENT_RATE = new BigDecimal("0.30");

    private InvoiceId id;
    private EventBookingId bookingId;
    private LocalDateTime invoiceDate;
    private ContactInfo contactInfo;
    private InvoiceStatus invoiceStatus;
    private PaymentMethod paymentMethod;
    private BigDecimal advancePayment;
    private LocalDateTime created;
    private LocalDateTime updated;
    private List<InvoiceItem> items = new ArrayList<>();

    @Builder
    public Invoice(LocalDateTime updated, InvoiceId id, EventBookingId bookingId, LocalDateTime invoiceDate, ContactInfo contactInfo, InvoiceStatus invoiceStatus, PaymentMethod paymentMethod, BigDecimal advancePayment, LocalDateTime created, List<InvoiceItem> items) {
        this.updated = updated;
        this.id = id;
        this.bookingId = bookingId;
        this.invoiceDate = invoiceDate;
        this.contactInfo = contactInfo;
        this.invoiceStatus = invoiceStatus;
        this.paymentMethod = paymentMethod;
        this.advancePayment = advancePayment;
        this.created = created;
        this.items = items == null ? new ArrayList<>() : new ArrayList<>(items);
    }

    public static Invoice createInterim(PaymentMethod paymentMethod, List<InvoiceItem> items) {
        Invoice invoice = InvoiceBuilder.invoice()
                .invoiceDate(LocalDateTime.now())
                .invoiceStatus(InvoiceStatus.INTERM)
                .paymentMethod(paymentMethod)
                .items(items)
                .build();
        invoice.recalculateAdvancePayment();
        return invoice;
    }

    public static Invoice createInterimFor(EventBooking booking, Event event, Customer customer) {
        Invoice invoice = createInterim(booking.getPaymentMethod(), List.of(InvoiceItem.forBooking(booking, event)));
        invoice.bookingId = booking.getId();
        invoice.contactInfo = customer == null ? null : customer.getContactInfo();
        return invoice;
    }

    // no Items list so that customer can only change contact info and payment method
    // Items and prices only come from the booking (createInterimFor)
    public void requestChanges(ContactInfo contactInfo, PaymentMethod paymentMethod)
            throws InvoiceNotEditableException {
        ensureInterim();
        this.contactInfo = contactInfo;
        this.paymentMethod = paymentMethod;
    }

    public void confirm() throws InvoiceNotEditableException {
        ensureInterim();
        this.invoiceStatus = InvoiceStatus.FINAL;
        this.invoiceDate = LocalDateTime.now();
    }

    public boolean isEditable() {
        return invoiceStatus == InvoiceStatus.INTERM;
    }

    private void ensureInterim() throws InvoiceNotEditableException {
        if (!isEditable()) {
            throw new InvoiceNotEditableException();
        }
    }

    private void recalculateAdvancePayment() {
        this.advancePayment = getGrossTotal().multiply(ADVANCE_PAYMENT_RATE).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getNetTotal() {
        return sum(InvoiceItem::getNetAmount);
    }

    public BigDecimal getVatTotal() {
        return sum(InvoiceItem::getVatAmount);
    }

    public BigDecimal getGrossTotal() {
        return getNetTotal().add(getVatTotal());
    }

    public BigDecimal getRemainingAmount() {
        return advancePayment == null ? getGrossTotal() : getGrossTotal().subtract(advancePayment);
    }

    private BigDecimal sum(Function<InvoiceItem, BigDecimal> amount) {
        return items.stream().map(amount).reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public List<InvoiceItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public InvoiceId getId() {
        return id;
    }

    public EventBookingId getBookingId() {
        return bookingId;
    }

    public LocalDateTime getInvoiceDate() {
        return invoiceDate;
    }

    public ContactInfo getContactInfo() {
        return contactInfo;
    }

    public InvoiceStatus getInvoiceStatus() {
        return invoiceStatus;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public BigDecimal getAdvancePayment() {
        return advancePayment;
    }

    public LocalDateTime getCreated() {
        return created;
    }

    public LocalDateTime getUpdated() {
        return updated;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Invoice invoice = (Invoice) o;
        return Objects.equals(bookingId, invoice.bookingId) && Objects.equals(invoiceDate, invoice.invoiceDate) && Objects.equals(contactInfo, invoice.contactInfo) && invoiceStatus == invoice.invoiceStatus && paymentMethod == invoice.paymentMethod && Objects.equals(advancePayment, invoice.advancePayment);
    }

    @Override
    public int hashCode() {
        return Objects.hash(bookingId, invoiceDate, contactInfo, invoiceStatus, paymentMethod, advancePayment);
    }

}
