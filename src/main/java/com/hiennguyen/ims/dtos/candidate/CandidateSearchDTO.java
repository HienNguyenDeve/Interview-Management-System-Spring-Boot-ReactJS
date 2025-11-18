package com.hiennguyen.ims.dtos.candidate;

import java.util.Set;
import java.util.UUID;

import com.hiennguyen.ims.dtos.SearchDTO;
import com.hiennguyen.ims.enums.CandidateStatus;
import com.hiennguyen.ims.enums.HighestLevel;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CandidateSearchDTO extends SearchDTO{
    private UUID positionId;

    private UUID recruiterId;

    private Set<UUID> skillId;

    private Integer yearsOfExprience;

    private HighestLevel highestLevel;

    private CandidateStatus candidateStatus;

    private Boolean gender;

    private Boolean isActive;
}
