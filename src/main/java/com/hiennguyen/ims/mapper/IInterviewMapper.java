package com.hiennguyen.ims.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import com.hiennguyen.ims.dtos.interview.InterviewBaseDTO;
import com.hiennguyen.ims.dtos.interview.InterviewCreateUpdateDTO;
import com.hiennguyen.ims.dtos.interview.InterviewMasterDTO;
import com.hiennguyen.ims.entities.Interview;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface IInterviewMapper {
    InterviewMasterDTO toMasterDTO(Interview entity);

    InterviewBaseDTO toBaseDTO(Interview entity);

    Interview toEntity(InterviewCreateUpdateDTO dto);

    // Keep the insertedAt, updateAt, deleteAt fields as they are
    @Mapping(target = "insertedAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    void updateEntity(InterviewCreateUpdateDTO dto, @MappingTarget Interview entity);
}
