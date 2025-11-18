package com.hiennguyen.ims.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.hiennguyen.ims.entities.Skill;

public interface ISkillRepository extends JpaRepository<Skill, UUID>, JpaSpecificationExecutor<Skill>{
    Skill findByName(String name);
}
