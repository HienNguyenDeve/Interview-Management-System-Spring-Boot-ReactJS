package com.hiennguyen.ims.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import com.hiennguyen.ims.dtos.candidate.CandidateBaseDTO;
import com.hiennguyen.ims.dtos.candidate.CandidateCreateUpdateDTO;
import com.hiennguyen.ims.dtos.candidate.CandidateMasterDTO;
import com.hiennguyen.ims.entities.Candidate;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ICandidateMapper {
    CandidateMasterDTO toMasterDTO(Candidate entity);

    CandidateBaseDTO toBaseDTO(Candidate entity);

    Candidate toEntity(CandidateCreateUpdateDTO dto);

    // Keep the insertedAt, updateAt, deleteAt fields as they are
    @Mapping(target = "insertedAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    void updateEntity(CandidateCreateUpdateDTO dto, @MappingTarget Candidate entity);
}
