package at.fhv.eventmangement.application.services;

import at.fhv.eventmangement.domain.IDs.InvoiceId;
import at.fhv.eventmangement.domain.IDs.EventId;
import at.fhv.eventmangement.domain.IDs.EventBookingId;
import at.fhv.eventmangement.application.dto.InvoiceDto;
import at.fhv.eventmangement.application.dto.InvoiceReviewDto;
import at.fhv.eventmangement.application.form.EventBookingForm;
import at.fhv.eventmangement.application.form.InvoiceForm;
import at.fhv.eventmangement.domain.exceptions.CustomerNotFoundException;
import at.fhv.eventmangement.domain.exceptions.EventNotFoundException;
import at.fhv.eventmangement.domain.exceptions.InvoiceNotEditableException;
import at.fhv.eventmangement.domain.exceptions.InvoiceNotFoundException;


public interface InvoiceService {
    InvoiceDto previewInvoice(EventId eventId, EventBookingForm form, String username)
            throws EventNotFoundException, CustomerNotFoundException;

    InvoiceDto getInvoice(InvoiceId id, String username) throws InvoiceNotFoundException;

    InvoiceDto getInvoiceForBooking(EventBookingId bookingId) throws InvoiceNotFoundException;

    InvoiceReviewDto getInvoiceReview(InvoiceId id, String username) throws InvoiceNotFoundException;

    InvoiceDto requestChanges(InvoiceId id, InvoiceForm form, String username) throws InvoiceNotFoundException, InvoiceNotEditableException;

    InvoiceDto confirm(InvoiceId id, String username) throws InvoiceNotFoundException, InvoiceNotEditableException;

    InvoiceDto confirm(InvoiceId id, InvoiceForm form, String username) throws InvoiceNotFoundException, InvoiceNotEditableException;
}
