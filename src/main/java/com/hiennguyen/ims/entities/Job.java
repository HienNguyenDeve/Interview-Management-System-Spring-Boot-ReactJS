package com.hiennguyen.ims.entities;

import java.time.LocalDate;
import java.util.Set;

import com.hiennguyen.ims.enums.JobStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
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
@Table(name = "jobs")
public class Job extends MasterEntity{
    @Column(nullable = false, columnDefinition = "NVARCHAR(255)")
    private String title;

    @Column(name = "start_date", nullable = false)
    private LocalDate starDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "working_address", nullable = false, length = 500)
    private String workingAddress;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "salary_from", nullable = false)
    private double salaryFrom;

    @Column(name = "salary_to", nullable = false)
    private double salaryTo;

    @Column(name = "status", nullable = false, length = 50)
    private JobStatus status;

    @ManyToMany
    @JoinTable(name = "job_skills", joinColumns = @JoinColumn(name = "job_id"), inverseJoinColumns = @JoinColumn(name = "skill_id"))
    private Set<Skill> skills;

    @ManyToMany
    @JoinTable(name = "job_benefits", joinColumns = @JoinColumn(name = "job_id"), inverseJoinColumns = @JoinColumn(name = "benefit_id"))
    private Set<Benefit> benefits;

    @ManyToMany
    @JoinTable(name = "job_levels", joinColumns = @JoinColumn(name = "job_id"), inverseJoinColumns = @JoinColumn(name = "level_id"))
    private Set<Level> levels;
}
