package com.hiennguyen.ims.dtos.interview;

import java.time.ZonedDateTime;
import java.util.Set;

import com.hiennguyen.ims.dtos.MasterDTO;
import com.hiennguyen.ims.dtos.candidate.CandidateMasterDTO;
import com.hiennguyen.ims.dtos.job.JobDTO;
import com.hiennguyen.ims.dtos.user.RecruiterDTO;
import com.hiennguyen.ims.dtos.user.UserDTO;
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
public class InterviewMasterDTO extends MasterDTO{
    private String title;

    private String note;

    private String location;

    private String meetingId;

    private ZonedDateTime startDate;

    private ZonedDateTime endDate;

    private InterviewStatus status;

    private InterviewResult result;

    private RecruiterDTO recruiter;

    private JobDTO job;

    private CandidateMasterDTO candidate;

    private Set<UserDTO> interviewers;
}
