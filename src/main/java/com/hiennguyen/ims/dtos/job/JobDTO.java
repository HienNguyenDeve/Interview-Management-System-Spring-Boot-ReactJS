package com.hiennguyen.ims.dtos.job;

import java.time.LocalDate;
import java.util.Set;

import com.hiennguyen.ims.dtos.BaseDTO;
import com.hiennguyen.ims.dtos.benefit.BenefitDTO;
import com.hiennguyen.ims.dtos.level.LevelMasterDTO;
import com.hiennguyen.ims.dtos.skill.SkillDTO;
import com.hiennguyen.ims.enums.JobStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class JobDTO extends BaseDTO{
    private String title;

    private LocalDate startDate;

    private LocalDate endDate;

    private String workingAddress;

    private String description;

    private double salaryFrom;

    private double salaryTo;

    private JobStatus status;

    private Set<BenefitDTO> benefits;

    private Set<LevelMasterDTO> levels;

    private Set<SkillDTO> skills;
}
