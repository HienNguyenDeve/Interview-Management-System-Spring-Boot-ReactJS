package com.hiennguyen.ims.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import com.hiennguyen.ims.dtos.role.RoleBaseDTO;
import com.hiennguyen.ims.dtos.role.RoleCreateUpdateDTO;
import com.hiennguyen.ims.dtos.role.RoleMasterDTO;
import com.hiennguyen.ims.entities.Role;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface IRoleMapper {
    RoleMasterDTO toMasterDTO(Role entity);

    RoleBaseDTO toBaseDTO(Role entity);

    Role toEntity(RoleCreateUpdateDTO dto);

    // Keep the insertedAt, updateAt, deleteAt fields as they are
    @Mapping(target = "insertedAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    void updateEntity(RoleCreateUpdateDTO dto, @MappingTarget Role entity);
}
