package com.hiennguyen.ims.dtos.candidate;

import java.util.Date;
import java.util.Set;
import java.util.UUID;

import org.hibernate.validator.constraints.Length;

import com.hiennguyen.ims.enums.CandidateStatus;
import com.hiennguyen.ims.enums.HighestLevel;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CandidateCreateUpdateDTO {
    @NotBlank(message = "Full Name is required")
    @Length(min = 2, max = 255, message = "First Name must be between 2 and 255 characters")
    private String fullName;

    @NotBlank(message = "Email is required")
    @Length(min = 2, max = 50, message = "Email must be between 2 and 50 characters")
    private String email;

    @NotBlank(message = "Phone Number is required")
    @Length(min = 10, max = 20, message = "Phone Number must be between 10 and 20 characters")
    private String phoneNumber;

    @NotNull(message = "Date of Birth is required")
    @Past(message = "Date of Birth must be in the past")
    private Date dateOfBirth;

    @NotBlank(message = "Address is required")
    @Length(min = 2, max = 255, message = "Address must be between 2 and 255 characters")
    private String address;

    @Length(max = 500, message = "Note must be less than 500 characters")
    private String note;

    @NotNull(message = "Gender is required")
    private boolean gender;

    @NotNull(message = "Recruiter Id is required")
    private UUID recruiterId;

    @NotNull(message = "Position is required")
    private UUID positionId;

    @NotNull(message = "Year of experience is required")
    private int yearsOfExperience;

    @NotNull(message = "Highest Level is required")
    private HighestLevel highestLevel;

    @NotNull(message = "Candidate status is required")
    private CandidateStatus status;

    @NotBlank(message = "CV is required")
    @Length(max = 500, message = "CV must be less than 500 characters")
    private String cv;

    @NotEmpty(message = "Skill Ids is required")
    private Set<UUID> skillIds;
}
