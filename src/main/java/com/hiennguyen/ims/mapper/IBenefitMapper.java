package com.hiennguyen.ims.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import com.hiennguyen.ims.dtos.benefit.BenefitBaseDTO;
import com.hiennguyen.ims.dtos.benefit.BenefitCreateUpdateDTO;
import com.hiennguyen.ims.dtos.benefit.BenefitMasterDTO;
import com.hiennguyen.ims.entities.Benefit;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface IBenefitMapper {
    BenefitMasterDTO toMasterDTO(Benefit entity);

    BenefitBaseDTO toBaseDTO(Benefit entity);

    Benefit toEntity(BenefitCreateUpdateDTO dto);

    // Keep the insertedAt, updateAt, deleteAt fields as they are
    @Mapping(target = "insertedAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    void updateEntity(BenefitCreateUpdateDTO dto, @MappingTarget Benefit entity);
}
