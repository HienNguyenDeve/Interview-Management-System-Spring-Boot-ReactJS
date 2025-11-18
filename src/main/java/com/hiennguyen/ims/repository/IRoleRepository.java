package com.hiennguyen.ims.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.hiennguyen.ims.entities.Role;

public interface IRoleRepository extends JpaRepository<Role, UUID>, JpaSpecificationExecutor<Role>{
    Role findByName(String name);
    Boolean existsByName(String name);
}
