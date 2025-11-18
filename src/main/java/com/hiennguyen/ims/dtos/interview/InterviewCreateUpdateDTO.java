package com.hiennguyen.ims.dtos.interview;

import java.time.ZonedDateTime;
import java.util.Set;
import java.util.UUID;

import org.hibernate.validator.constraints.Length;

import com.hiennguyen.ims.enums.InterviewResult;
import com.hiennguyen.ims.enums.InterviewStatus;
import com.hiennguyen.ims.validations.DateRange;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@DateRange(
    startField = "startDate",
    endField = "endDate",
    message = "End date must be after start date"
)
public class InterviewCreateUpdateDTO {
    @NotBlank(message = "Title is required")
    @Length(min = 2, max = 255, message = "Title must be between 2 and 255 characters")
    private String title;

    @Length(max = 500, message = "Note must be less than 500 characters")
    private String note;

    @Length(max = 500, message = "Location must be less than 500 characters")
    private String location;

    @Length(max = 500, message = "Meeting ID must be less than 500 characters")
    private String meetingId;

    @Future(message = "Start date must be in the future")
    private ZonedDateTime startDate;

    @Future(message = "End date must be in the future")
    private ZonedDateTime endDate;

    @NotNull(message = "Recruiter is required")
    private UUID recruiterId;

    @NotNull(message = "Job is required")
    private UUID jobId;

    @NotNull(message = "Candidate is required")
    private UUID candidateId;

    @NotEmpty(message = "Interviewer is required")
    private Set<UUID> interviewerIds;

    @NotNull(message = "Status is required")
    private InterviewStatus status;

    private InterviewResult result;
}
