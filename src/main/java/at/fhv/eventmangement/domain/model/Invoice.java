package at.fhv.eventmangement.domain.model;

import at.fhv.eventmangement.domain.IDs.EventBookingId;
import at.fhv.eventmangement.domain.IDs.InvoiceId;
import at.fhv.eventmangement.domain.exceptions.DomainValidationException;
import at.fhv.eventmangement.domain.exceptions.InvoiceNotEditableException;
import at.fhv.eventmangement.domain.exceptions.ValidationError;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;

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

    public Invoice(Builder b) {
        this.updated = b.updated;
        this.id = b.id;
        this.bookingId = b.bookingId;
        this.invoiceDate = b.invoiceDate;
        this.contactInfo = b.contactInfo;
        this.invoiceStatus = b.invoiceStatus;
        this.paymentMethod = b.paymentMethod;
        this.advancePayment = b.advancePayment;
        this.created = b.created;
        this.items = b.items == null ? new ArrayList<>() : new ArrayList<>(b.items);
    }

    public static Builder builder(){
        return new Builder();
    }

    public static Invoice createInterim(PaymentMethod paymentMethod, List<InvoiceItem> items) {
        Invoice invoice = Invoice.builder()
                .setInvoiceDate(LocalDateTime.now())
                .setInvoiceStatus(InvoiceStatus.INTERM)
                .setPaymentMethod(paymentMethod)
                .setItems(items)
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

    public static final class Builder
    {
        private InvoiceId id;
        private EventBookingId bookingId;
        private LocalDateTime invoiceDate;
        private ContactInfo contactInfo;
        private InvoiceStatus invoiceStatus;
        private PaymentMethod paymentMethod;
        private BigDecimal advancePayment;
        private LocalDateTime created;
        private LocalDateTime updated;
        private List<InvoiceItem> items;

        public Builder setId(InvoiceId id) {
            this.id = id;
            return this;
        }

        public Builder setBookingId(EventBookingId bookingId) {
            this.bookingId = bookingId;
            return this;
        }

        public Builder setInvoiceDate(LocalDateTime invoiceDate) {
            this.invoiceDate = invoiceDate;
            return this;
        }

        public Builder setContactInfo(ContactInfo contactInfo) {
            this.contactInfo = contactInfo;
            return this;
        }

        public Builder setInvoiceStatus(InvoiceStatus invoiceStatus) {
            this.invoiceStatus = invoiceStatus;
            return this;
        }

        public Builder setPaymentMethod(PaymentMethod paymentMethod) {
            this.paymentMethod = paymentMethod;
            return this;
        }

        public Builder setAdvancePayment(BigDecimal advancePayment) {
            this.advancePayment = advancePayment;
            return this;
        }

        public Builder setCreated(LocalDateTime created) {
            this.created = created;
            return this;
        }

        public Builder setUpdated(LocalDateTime updated) {
            this.updated = updated;
            return this;
        }

        public Builder setItems(List<InvoiceItem> items) {
            this.items = items;
            return this;
        }

        public Invoice build()
        {
            List<ValidationError> errors = new ArrayList<>();

            if(invoiceStatus == null)
            {
                errors.add(new ValidationError("invoiceStatus","must not be null"));
            }

            if(paymentMethod == null)
            {
                errors.add(new ValidationError("paymentMethod","must not be null"));
            }

            if (!errors.isEmpty()) {
                throw new DomainValidationException("Invoice", errors);
            }

            return new Invoice(this);
        }
    }
}
