package com.hiennguyen.ims.entities;

import java.time.ZonedDateTime;
import java.util.Set;

import org.hibernate.annotations.TimeZoneStorage;
import org.hibernate.annotations.TimeZoneStorageType;

import com.hiennguyen.ims.enums.InterviewResult;
import com.hiennguyen.ims.enums.InterviewStatus;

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
@Table(name = "interviews")
public class Interview extends MasterEntity{
    @Column(nullable = false, columnDefinition = "NVARCHAR(255)")
    private String title;

    @Column(columnDefinition = "NVARCHAR(500)")
    private String note;

    @Column(columnDefinition = "NVARCHAR(500)")
    private String location;

    private String meetingId;

    @TimeZoneStorage(TimeZoneStorageType.NATIVE)
    @Column(columnDefinition = "TIMESTAMP")
    private ZonedDateTime startDate;

    @TimeZoneStorage(TimeZoneStorageType.NATIVE)
    @Column(columnDefinition = "TIMESTAMP")
    private ZonedDateTime endDate;

    @Column(nullable = false)
    private InterviewStatus status;

    private InterviewResult result;

    @ManyToOne
    @JoinColumn(name = "recruiter_id")
    private User recruiter;

    @ManyToOne
    @JoinColumn(name = "job_id")
    private Job job;

    @ManyToOne
    @JoinColumn(name = "candidate_id")
    private Candidate candidate;

    @ManyToMany
    @JoinTable(name = "schedule_interviewers", 
        joinColumns = @JoinColumn(name = "schedule_id"), 
        inverseJoinColumns = @JoinColumn(name = "interviewer_id"))
    private Set<User> interviewers;
}
