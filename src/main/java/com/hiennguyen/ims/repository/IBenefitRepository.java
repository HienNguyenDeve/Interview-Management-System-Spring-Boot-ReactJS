package com.hiennguyen.ims.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.hiennguyen.ims.entities.Benefit;

public interface IBenefitRepository extends JpaRepository<Benefit, UUID>, JpaSpecificationExecutor<Benefit>{
    Benefit findByTitle(String title);
}
