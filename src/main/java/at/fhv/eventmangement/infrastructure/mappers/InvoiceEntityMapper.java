package at.fhv.eventmangement.infrastructure.mappers;

import at.fhv.eventmangement.domain.IDs.EventBookingId;
import at.fhv.eventmangement.domain.IDs.InvoiceId;
import at.fhv.eventmangement.domain.IDs.InvoiceItemId;
import at.fhv.eventmangement.domain.model.Invoice;
import at.fhv.eventmangement.domain.model.InvoiceItem;
import at.fhv.eventmangement.infrastructure.entities.InvoiceEntity;
import at.fhv.eventmangement.infrastructure.entities.InvoiceItemEntity;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface InvoiceEntityMapper {
    Invoice toDomain(InvoiceEntity entity);
    InvoiceEntity toEntity(Invoice domain);

    @Mapping(target = "invoiceId", source = "invoice.id")
    InvoiceItem toDomain(InvoiceItemEntity entity);

    @Mapping(target = "invoice", ignore = true)
    InvoiceItemEntity toEntity(InvoiceItem domain);

    @AfterMapping
    default void linkItems(@MappingTarget InvoiceEntity invoice) {
        if (invoice.getItems() != null) {
            invoice.getItems().forEach(item -> item.setInvoice(invoice));
        }
    }

    default UUID getUUID(InvoiceId id){
        return id == null ? null : id.id();
    }

    default InvoiceId getId(UUID id){
        return id == null ? null : new InvoiceId(id);
    }

    default UUID getUUID(InvoiceItemId id){
        return id == null ? null : id.id();
    }

    default InvoiceItemId getInvoiceItemId(UUID id){
        return id == null ? null : new InvoiceItemId(id);
    }

    default UUID getUUID(EventBookingId id){
        return id == null ? null : id.id();
    }

    default EventBookingId getEventBookingId(UUID id){
        return id == null ? null : new EventBookingId(id);
    }
}
