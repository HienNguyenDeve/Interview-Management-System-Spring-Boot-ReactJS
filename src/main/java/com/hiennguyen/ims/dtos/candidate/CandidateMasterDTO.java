package com.hiennguyen.ims.dtos.candidate;

import java.util.Date;
import java.util.Set;

import com.hiennguyen.ims.dtos.MasterDTO;
import com.hiennguyen.ims.dtos.position.PositionDTO;
import com.hiennguyen.ims.dtos.skill.SkillDTO;
import com.hiennguyen.ims.dtos.user.RecruiterDTO;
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
public class CandidateMasterDTO extends MasterDTO{
    private String fullName;

    private String email;

    private String phoneNumber;

    private Date dateOfBirth;

    private boolean isActive;

    private boolean gender;

    private String address;

    private String note;

    private PositionDTO position;
    
    private int yearsOfExperience;
    
    private HighestLevel highestLevel;
    
    private CandidateStatus status;

    private String cv;

    private RecruiterDTO recruiter;

    private Set<SkillDTO> skills;
}
