package com.hiennguyen.ims.dtos.job;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

import com.hiennguyen.ims.dtos.SearchDTO;
import com.hiennguyen.ims.enums.JobStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class JobSearchDTO extends SearchDTO{
    private Double salaryFrom;

    private Double salaryTo;

    private LocalDate startDate;

    private LocalDate endDate;

    private JobStatus status;

    private Set<UUID> benefitIds;

    private Set<UUID> levelIds;
    
    private Set<UUID> skillIds;

}
