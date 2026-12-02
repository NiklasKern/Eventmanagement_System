package at.fhv.eventmangement.application.mappers;

import at.fhv.eventmangement.application.dto.UserAccountDto;
import at.fhv.eventmangement.domain.IDs.RoleId;
import at.fhv.eventmangement.domain.IDs.UserAccountId;
import at.fhv.eventmangement.domain.model.UserAccount;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface UserAccountMapper {
    @Mapping(target = "roleId", source = "role.id")
    @Mapping(target = "roleName", source = "role.name")
    @Mapping(target = "customerId", source = "customer.id")
    @Mapping(target = "eventOrganizerId", source = "organizer.id")
    UserAccountDto toDto(UserAccount account);

    default UUID getUUID(UserAccountId id){
        return id == null ? null : id.id();
    }

    default UserAccountId getId(UUID id){
        return id == null ? null : new UserAccountId(id);
    }
}
