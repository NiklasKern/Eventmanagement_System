package at.fhv.eventmangement.infrastructure.mappers;

import at.fhv.eventmangement.domain.IDs.UserAccountId;
import at.fhv.eventmangement.domain.model.UserAccount;
import at.fhv.eventmangement.infrastructure.entities.UserAccountEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(componentModel = "spring", uses = {RoleEntityMapper.class, CustomerEntityMapper.class, EventOrganizerEntityMapper.class})
public interface UserAccountEntityMapper {
    @Mapping(target = "roleId", source = "role.id")
    @Mapping(target = "customerId", source = "customer.id")
    @Mapping(target = "organizerId", source = "organizer.id")
    UserAccount toDomain(UserAccountEntity entity);

    @Mapping(target = "role", ignore = true)
    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "organizer", ignore = true)
    UserAccountEntity toEntity(UserAccount domain);

    default UUID getUUID(UserAccountId id){
        return id == null ? null : id.id();
    }

    default UserAccountId getId(UUID id){
        return id == null ? null : new UserAccountId(id);
    }
}
