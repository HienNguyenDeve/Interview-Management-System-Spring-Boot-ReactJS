package com.hiennguyen.ims.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import com.hiennguyen.ims.dtos.skill.SkillBaseDTO;
import com.hiennguyen.ims.dtos.skill.SkillCreateUpdateDTO;
import com.hiennguyen.ims.dtos.skill.SkillMasterDTO;
import com.hiennguyen.ims.entities.Skill;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ISkillMapper {
    SkillMasterDTO toMasterDTO(Skill entity);

    SkillBaseDTO toBaseDTO(Skill entity);

    Skill toEntity(SkillCreateUpdateDTO dto);

    // Keep the insertedAt, updateAt, deleteAt fields as they are
    @Mapping(target = "insertedAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    void updateEntity(SkillCreateUpdateDTO dto, @MappingTarget Skill entity);
}
