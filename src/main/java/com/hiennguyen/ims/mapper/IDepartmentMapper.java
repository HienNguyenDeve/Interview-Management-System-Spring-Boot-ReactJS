package com.hiennguyen.ims.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import com.hiennguyen.ims.dtos.department.DepartmentBaseDTO;
import com.hiennguyen.ims.dtos.department.DepartmentCreateUpdateDTO;
import com.hiennguyen.ims.dtos.department.DepartmentMasterDTO;
import com.hiennguyen.ims.entities.Department;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface IDepartmentMapper {
    DepartmentMasterDTO toMasterDTO(Department entity);

    DepartmentBaseDTO toBaseDTO(Department entity);

    Department toEntity(DepartmentCreateUpdateDTO dto);

    // Keep the insertedAt, updateAt, deleteAt fields as they are
    @Mapping(target = "insertedAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    void updateEntity(DepartmentCreateUpdateDTO dto, @MappingTarget Department entity);
}
