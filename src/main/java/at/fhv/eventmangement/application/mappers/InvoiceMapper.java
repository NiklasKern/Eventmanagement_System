package at.fhv.eventmangement.application.mappers;

import at.fhv.eventmangement.application.dto.InvoiceDto;
import at.fhv.eventmangement.application.dto.InvoiceItemDto;
import at.fhv.eventmangement.application.form.InvoiceForm;
import at.fhv.eventmangement.domain.IDs.InvoiceId;
import at.fhv.eventmangement.domain.model.Invoice;
import at.fhv.eventmangement.domain.model.InvoiceItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(componentModel = "spring", uses = ContactInfoMapper.class)
public interface InvoiceMapper {
    @Mapping(target = "eventBookingId", source = "bookingId")
    InvoiceDto toDto(Invoice invoice);
    InvoiceItemDto toDto(InvoiceItem item);

    default UUID getUUID(InvoiceId id){
        return id == null ? null : id.id();
    }

    default InvoiceId getId(UUID id){
        return id == null ? null : new InvoiceId(id);
    }

    default InvoiceForm toForm(InvoiceDto invoice) {
        return InvoiceForm.builder()
                .name(invoice.contactInfo() == null ? null : invoice.contactInfo().name())
                .address(invoice.contactInfo() == null ? null : invoice.contactInfo().address())
                .email(invoice.contactInfo() == null ? null : invoice.contactInfo().email())
                .paymentMethod(invoice.paymentMethod())
                .build();
    }
}