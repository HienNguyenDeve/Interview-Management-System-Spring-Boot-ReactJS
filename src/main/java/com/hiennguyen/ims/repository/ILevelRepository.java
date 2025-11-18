package com.hiennguyen.ims.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.hiennguyen.ims.entities.Level;

public interface ILevelRepository extends JpaRepository<Level, UUID>, JpaSpecificationExecutor<Level>{
    Level findByTitle(String title);
}
