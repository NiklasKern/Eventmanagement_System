package at.fhv.eventmangement.infrastructure.mappers;

import at.fhv.eventmangement.domain.IDs.CustomerId;
import at.fhv.eventmangement.domain.model.Customer;
import at.fhv.eventmangement.infrastructure.entities.CustomerEntity;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface CustomerEntityMapper {
    Customer toDomain(CustomerEntity entity);
    CustomerEntity toEntity(Customer domain);

    default UUID getUUID(CustomerId id){
        return id == null ? null : id.id();
    }

    default CustomerId getId(UUID id){
        return id == null ? null : new CustomerId(id);
    }
}
