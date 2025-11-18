package com.hiennguyen.ims.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.hiennguyen.ims.entities.Interview;

public interface IInterviewRepository extends JpaRepository<Interview, UUID>, JpaSpecificationExecutor<Interview>{
    Interview findByTitle(String title);
    Boolean existsByTitle(String title);
}
