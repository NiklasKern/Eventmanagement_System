package at.fhv.eventmangement.infrastructure.mappers;

import at.fhv.eventmangement.domain.IDs.RoleId;
import at.fhv.eventmangement.domain.model.Role;
import at.fhv.eventmangement.infrastructure.entities.RoleEntity;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface RoleEntityMapper {
    Role toDomain(RoleEntity entity);
    RoleEntity toEntity(Role domain);

    default UUID getUUID(RoleId id){
        return id == null ? null : id.id();
    }

    default RoleId getId(UUID id){
        return id == null ? null : new RoleId(id);
    }
}
