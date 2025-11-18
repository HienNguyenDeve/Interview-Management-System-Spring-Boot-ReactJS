package com.hiennguyen.ims.dtos.interview;

import java.time.ZonedDateTime;
import java.util.Set;
import java.util.UUID;

import com.hiennguyen.ims.dtos.SearchDTO;
import com.hiennguyen.ims.enums.InterviewResult;
import com.hiennguyen.ims.enums.InterviewStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InterviewSearchDTO extends SearchDTO{
    private ZonedDateTime startDate;

    private ZonedDateTime endDate;

    private UUID recruiterId;

    private UUID jobId;


    private UUID candidateId;

    private Set<UUID> interviewerIds;

    private InterviewStatus status;

    private InterviewResult result;
}
