package at.fhv.eventmangement.application.dto;

import at.fhv.eventmangement.domain.IDs.EventBookingId;
import at.fhv.eventmangement.domain.IDs.InvoiceId;
import at.fhv.eventmangement.domain.model.InvoiceStatus;
import at.fhv.eventmangement.domain.model.PaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record InvoiceDto(
        InvoiceId id,
        EventBookingId eventBookingId,
        LocalDateTime invoiceDate,
        ContactInfoDto contactInfo,
        InvoiceStatus invoiceStatus,
        PaymentMethod paymentMethod,
        List<InvoiceItemDto> items,
        BigDecimal netTotal,
        BigDecimal vatTotal,
        BigDecimal grossTotal,
        BigDecimal advancePayment,
        BigDecimal remainingAmount,
        boolean editable
) {
}
