package com.hiennguyen.ims.entities;

import java.time.LocalDate;
import java.util.Set;

import com.hiennguyen.ims.enums.CandidateStatus;
import com.hiennguyen.ims.enums.HighestLevel;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "candidates")
public class Candidate extends MasterEntity{
    @Column(nullable = false, columnDefinition = "NVARCHAR(255)")
    private String fullName;

    @Column(unique = true, nullable = false, columnDefinition = "VARCHAR(50)")
    private String email;

    @Column(unique = true, nullable = false, columnDefinition = "VARCHAR(20)")
    private String phoneNumber;

    @Column(nullable = false)
    private LocalDate dateOfBirth;

    @Column(nullable = false)
    private String address;

    @Column(nullable = false)
    private boolean gender;

    @Column(nullable = false)
    private boolean isActive;

    private String note;

    private String cv;

    private int yearsOfExperience;

    private HighestLevel highestLevel;

    @ManyToOne
    @JoinColumn(name = "position_id", nullable = false)
    private Position position;

    private CandidateStatus status;

    @ManyToOne
    @JoinColumn(name = "recruiter_id")
    private User recruiter;

    @ManyToMany
    @JoinTable(name = "candidate_skills",
        joinColumns = @JoinColumn(name = "candidate_id"),
        inverseJoinColumns = @JoinColumn(name = "skill_id"))
    private Set<Skill> skills;
}
