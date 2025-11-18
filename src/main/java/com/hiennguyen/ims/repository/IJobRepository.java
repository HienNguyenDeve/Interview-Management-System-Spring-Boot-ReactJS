package com.hiennguyen.ims.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.hiennguyen.ims.entities.Job;

public interface IJobRepository extends JpaRepository<Job, UUID>, JpaSpecificationExecutor<Job>{
    Job findByTitle(String title);

    Boolean existsByTitle(String title);
}
