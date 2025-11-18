package com.hiennguyen.ims.dtos.skill;

import com.hiennguyen.ims.dtos.MasterDTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SkillMasterDTO extends MasterDTO{
    private String name;

    private String description;
}
