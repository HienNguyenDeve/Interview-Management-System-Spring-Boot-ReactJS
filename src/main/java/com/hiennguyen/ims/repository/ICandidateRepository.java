package com.hiennguyen.ims.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.hiennguyen.ims.entities.Candidate;

public interface ICandidateRepository extends JpaRepository<Candidate, UUID>, JpaSpecificationExecutor<Candidate>{
    Candidate findByEmail(String email);

    Candidate findByEmailOrPhoneNumber(String email, String phoneNumber);

    Boolean existsByEmail(String email);
}
