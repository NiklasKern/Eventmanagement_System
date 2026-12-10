package at.fhv.eventmangement.application.mappers;

import at.fhv.eventmangement.application.dto.UserAccountDto;
import at.fhv.eventmangement.domain.IDs.UserAccountId;
import at.fhv.eventmangement.domain.model.Role;
import at.fhv.eventmangement.domain.model.UserAccount;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface UserAccountMapper {
    @Mapping(target = "id", source = "account.id")
    @Mapping(target = "roleName", source = "role.name")
    @Mapping(target = "eventOrganizerId", source = "account.organizerId")
    UserAccountDto toDto(UserAccount account, Role role);

    default UUID getUUID(UserAccountId id){
        return id == null ? null : id.id();
    }

    default UserAccountId getId(UUID id){
        return id == null ? null : new UserAccountId(id);
    }
}
