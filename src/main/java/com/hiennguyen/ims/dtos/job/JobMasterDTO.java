package com.hiennguyen.ims.dtos.job;

import java.time.LocalDate;
import java.util.Set;

import com.hiennguyen.ims.dtos.MasterDTO;
import com.hiennguyen.ims.entities.Benefit;
import com.hiennguyen.ims.entities.Level;
import com.hiennguyen.ims.entities.Skill;
import com.hiennguyen.ims.enums.JobStatus;

import jakarta.persistence.Column;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class JobMasterDTO extends MasterDTO{
    private String title;

    private LocalDate starDate;

    private LocalDate endDate;

    private String workingAddress;

    private String description;

    private double salaryFrom;

    private double salaryTo;

    private JobStatus status;

    private Set<Skill> skills;

    private Set<Benefit> benefits;

    private Set<Level> levels;
}
