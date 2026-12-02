package at.fhv.eventmangement.presentation.rest;

import at.fhv.eventmangement.application.dto.EventDto;
import at.fhv.eventmangement.application.dto.InvoiceDto;
import at.fhv.eventmangement.application.form.EventBookingForm;
import at.fhv.eventmangement.application.services.EventService;
import at.fhv.eventmangement.application.services.InvoiceService;
import at.fhv.eventmangement.domain.IDs.EventId;
import at.fhv.eventmangement.domain.exceptions.CustomerNotFoundException;
import at.fhv.eventmangement.domain.exceptions.EventNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;


@RestController
@RequestMapping("/customer")
public class CustomerEventRestController {

    private final EventService eventService;
    private final InvoiceService invoiceService;

    public CustomerEventRestController(EventService eventService, InvoiceService invoiceService) {
        this.eventService = eventService;
        this.invoiceService = invoiceService;
    }

    @GetMapping("/event/{id}/info")
    public EventDto getEventInfo(@PathVariable UUID id) throws EventNotFoundException {
        return eventService.getEventById(new EventId(id));
    }

    @GetMapping("/event/{id}/invoice-preview")
    public InvoiceDto getInvoicePreview(@PathVariable UUID id, @ModelAttribute EventBookingForm form,
                                        Authentication authentication) throws EventNotFoundException, CustomerNotFoundException {
        return invoiceService.previewInvoice(new EventId(id), form, authentication.getName());
    }
}
