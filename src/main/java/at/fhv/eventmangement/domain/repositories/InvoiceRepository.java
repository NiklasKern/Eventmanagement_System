package at.fhv.eventmangement.domain.repositories;

import at.fhv.eventmangement.domain.IDs.InvoiceId;

import at.fhv.eventmangement.domain.IDs.EventBookingId;

import at.fhv.eventmangement.domain.model.Invoice;

import java.util.Optional;

public interface InvoiceRepository {
    Invoice save(Invoice invoice);
    Optional<Invoice> findById(InvoiceId id);
    Optional<Invoice> findByBookingId(EventBookingId bookingId);
}
