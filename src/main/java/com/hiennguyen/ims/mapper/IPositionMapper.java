package com.hiennguyen.ims.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import com.hiennguyen.ims.dtos.position.PositionBaseDTO;
import com.hiennguyen.ims.dtos.position.PositionCreateUpdateDTO;
import com.hiennguyen.ims.dtos.position.PositionMasterDTO;
import com.hiennguyen.ims.entities.Position;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface IPositionMapper {
    PositionMasterDTO toMasterDTO(Position entity);

    PositionBaseDTO toBaseDTO(Position entity);

    Position toEntity(PositionCreateUpdateDTO dto);

    // Keep the insertedAt, updateAt, deleteAt fields as they are
    @Mapping(target = "insertedAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    void updateEntity(PositionCreateUpdateDTO dto, @MappingTarget Position entity);
}
