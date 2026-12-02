package at.fhv.eventmangement.presentation.rest;

import at.fhv.eventmangement.domain.IDs.InvoiceId;
import at.fhv.eventmangement.application.dto.InvoiceDto;
import at.fhv.eventmangement.application.form.InvoiceForm;
import at.fhv.eventmangement.application.services.InvoiceService;
import at.fhv.eventmangement.domain.exceptions.InvoiceNotEditableException;
import at.fhv.eventmangement.domain.exceptions.InvoiceNotFoundException;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/customer")
public class CustomerInvoiceRestController {

    private final InvoiceService invoiceService;

    public CustomerInvoiceRestController(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    @GetMapping("/invoice/{id}/info")
    public InvoiceDto getInvoice(@PathVariable InvoiceId id, Authentication authentication) throws InvoiceNotFoundException {
        return invoiceService.getInvoice(id, authentication.getName());
    }

    @PutMapping("/invoice/{id}")
    public InvoiceDto requestChanges(@PathVariable InvoiceId id, @Valid @RequestBody InvoiceForm form, Authentication authentication)
            throws InvoiceNotFoundException, InvoiceNotEditableException {
        return invoiceService.requestChanges(id, form, authentication.getName());
    }

    @PutMapping("/invoice/{id}/confirm")
    public InvoiceDto confirm(@PathVariable InvoiceId id, Authentication authentication) throws InvoiceNotFoundException, InvoiceNotEditableException {
        return invoiceService.confirm(id, authentication.getName());
    }
}
