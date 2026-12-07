package at.fhv.eventmangement.application.dto;

import at.fhv.eventmangement.domain.IDs.InvoiceItemId;

import java.math.BigDecimal;

public record InvoiceItemDto(
        InvoiceItemId id,
        String description,
        Integer quantity,
        BigDecimal unitPrice,
        Integer vatRate,
        BigDecimal netAmount,
        BigDecimal vatAmount,
        BigDecimal grossAmount
) {
}
