package com.hiennguyen.ims.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.hiennguyen.ims.entities.Department;

public interface IDepartmentRepository extends JpaRepository<Department, UUID>, JpaSpecificationExecutor<Department>{
    Department findByName(String name);
    Boolean existsByName(String name);
}
