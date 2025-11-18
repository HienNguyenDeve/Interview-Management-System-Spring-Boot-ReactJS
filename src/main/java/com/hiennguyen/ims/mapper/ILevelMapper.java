package com.hiennguyen.ims.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import com.hiennguyen.ims.dtos.level.LevelBaseDTO;
import com.hiennguyen.ims.dtos.level.LevelCreateUpdateDTO;
import com.hiennguyen.ims.dtos.level.LevelMasterDTO;
import com.hiennguyen.ims.entities.Level;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ILevelMapper {
    LevelMasterDTO toMasterDTO(Level entity);

    LevelBaseDTO toBaseDTO(Level entity);

    Level toEntity(LevelCreateUpdateDTO dto);

    // Keep the insertedAt, updateAt, deleteAt fields as they are
    @Mapping(target = "insertedAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    void updateEntity(LevelCreateUpdateDTO dto, @MappingTarget Level entity);
}
