package at.fhv.eventmangement.application.mappers;

import at.fhv.eventmangement.application.dto.RoleDto;
import at.fhv.eventmangement.domain.IDs.RoleId;
import at.fhv.eventmangement.domain.model.Role;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface RoleMapper {
    RoleDto toDto(Role role);

    default UUID getUUID(RoleId id){
        return id == null ? null : id.id();
    }

    default RoleId getId(UUID id){
        return id == null ? null : new RoleId(id);
    }
}
