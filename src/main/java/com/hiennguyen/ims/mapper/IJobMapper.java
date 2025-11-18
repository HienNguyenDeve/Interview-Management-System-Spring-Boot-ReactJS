package com.hiennguyen.ims.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import com.hiennguyen.ims.dtos.job.JobBaseDTO;
import com.hiennguyen.ims.dtos.job.JobCreateUpdateDTO;
import com.hiennguyen.ims.dtos.job.JobMasterDTO;
import com.hiennguyen.ims.entities.Job;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface IJobMapper {
    JobMasterDTO toMasterDTO(Job entity);

    JobBaseDTO toBaseDTO(Job entity);

    Job toEntity(JobCreateUpdateDTO dto);

    // Keep the insertedAt, updateAt, deleteAt fields as they are
    @Mapping(target = "insertedAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    void updateEntity(JobCreateUpdateDTO dto, @MappingTarget Job entity);
}
