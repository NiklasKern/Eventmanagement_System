package at.fhv.eventmangement.domain.model;

import at.fhv.eventmangement.domain.IDs.InvoiceId;
import at.fhv.eventmangement.domain.IDs.InvoiceItemId;
import at.fhv.eventmangement.domain.exceptions.DomainValidationException;
import at.fhv.eventmangement.domain.exceptions.ValidationError;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class InvoiceItem {
    public static final int STANDARD_VAT_RATE = 20;

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy, HH:mm");

    private InvoiceItemId id;
    private InvoiceId invoiceId;
    private String description;
    private Integer quantity;
    private BigDecimal unitPrice;
    private Integer vatRate;
    private LocalDateTime created;
    private LocalDateTime updated;

    public InvoiceItem(Builder b) {
        this.vatRate = b.vatRate;
        this.id = b.id;
        this.invoiceId = b.invoiceId;
        this.description = b.description;
        this.quantity = b.quantity;
        this.unitPrice = b.unitPrice;
        this.created = b.created;
        this.updated = b.updated;
    }

    public static Builder builder(){
        return new Builder();
    }

    public static InvoiceItem forBooking(EventBooking booking, Event event) {
        EventDate date = event.resolveDateOrPlaceholder(booking.getEventDateId());
        String description = date.getStartTime() == null || date.getEndTime() == null
                ? event.getName()
                : event.getName() + " (" + date.getStartTime().format(DATE_FORMAT)
                        + " – " + date.getEndTime().format(DATE_FORMAT) + ")";
        return withStandardVat(description, booking.getPlaces(), event.getPrice());
    }

    public static InvoiceItem withStandardVat(String description, int quantity, BigDecimal unitPrice) {
        return InvoiceItem.builder()
                .setDescription(description)
                .setQuantity(quantity)
                .setUnitPrice(unitPrice)
                .setVatRate(STANDARD_VAT_RATE)
                .build();
    }

    public InvoiceItemId getId() {
        return id;
    }

    public InvoiceId getInvoiceId() {
        return invoiceId;
    }

    public String getDescription() {
        return description;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public Integer getVatRate() {
        return vatRate;
    }

    public LocalDateTime getCreated() {
        return created;
    }

    public LocalDateTime getUpdated() {
        return updated;
    }

    public BigDecimal getNetAmount() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getVatAmount() {
        return getNetAmount().multiply(BigDecimal.valueOf(vatRate))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    public BigDecimal getGrossAmount() {
        return getNetAmount().add(getVatAmount());
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        InvoiceItem that = (InvoiceItem) o;
        return Objects.equals(invoiceId, that.invoiceId) && Objects.equals(description, that.description) && Objects.equals(quantity, that.quantity) && Objects.equals(unitPrice, that.unitPrice) && Objects.equals(vatRate, that.vatRate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(invoiceId, description, quantity, unitPrice, vatRate);
    }

    public static final class Builder
    {
        private InvoiceItemId id;
        private InvoiceId invoiceId;
        private String description;
        private Integer quantity;
        private BigDecimal unitPrice;
        private Integer vatRate;
        private LocalDateTime created;
        private LocalDateTime updated;

        public Builder setId(InvoiceItemId id) {
            this.id = id;
            return this;
        }

        public Builder setInvoiceId(InvoiceId invoiceId) {
            this.invoiceId = invoiceId;
            return this;
        }

        public Builder setDescription(String description) {
            this.description = description;
            return this;
        }

        public Builder setQuantity(Integer quantity) {
            this.quantity = quantity;
            return this;
        }

        public Builder setUnitPrice(BigDecimal unitPrice) {
            this.unitPrice = unitPrice;
            return this;
        }

        public Builder setVatRate(Integer vatRate) {
            this.vatRate = vatRate;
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

        public InvoiceItem build()
        {
            List<ValidationError> errors = new ArrayList<>();

            if(description == null || description.isBlank())
            {
                errors.add(new ValidationError("description","must not be empty"));
            }

            if(quantity == null || quantity <= 0)
            {
                errors.add(new ValidationError("quantity","must be greater than 0"));
            }

            if(unitPrice == null || unitPrice.signum() < 0)
            {
                errors.add(new ValidationError("unitPrice","must not be negative"));
            }

            if(vatRate == null || vatRate < 0)
            {
                errors.add(new ValidationError("vatRate","must not be negative"));
            }

            if (!errors.isEmpty()) {
                throw new DomainValidationException("InvoiceItem", errors);
            }

            return new InvoiceItem(this);
        }
    }
}
