package com.hiennguyen.ims.dtos.job;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

import org.hibernate.validator.constraints.Length;

import com.hiennguyen.ims.enums.JobStatus;
import com.hiennguyen.ims.validations.DateRange;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@DateRange(
    startField = "startDate",
    endField = "endDate",
    message = "End date must be after start date"
)
public class JobCreateUpdateDTO {
    @NotBlank(message = "Title is required")
    @Length(min = 2, max = 255, message = "Title must be between 2 and 255 characters")
    private String title;

    @Future(message = "Start date must be in the future")
    private LocalDate starDate;

    @Future(message = "End date must be in the future")
    private LocalDate endDate;

    @Length(max = 500, message = "Working address must be less than 500 characters")
    private String workingAddress;

    @Length(max = 500, message = "Description must be less than 500 characters")
    private String description;

    @Min(value = 0, message = "Salary from must be greater than or equal to 0")
    private double salaryFrom;

    @Min(value = 0, message = "Salary to must be greater than or equal to 0")
    private double salaryTo;

    @NotNull(message = "Status is required")
    private JobStatus status;

    @NotEmpty(message = "Skill is required")
    private Set<UUID> skillIds;

    @NotEmpty(message = "Benefit is required")
    private Set<UUID> benefitIds;

    @NotEmpty(message = "Level is required")
    private Set<UUID> levelIds;
}
