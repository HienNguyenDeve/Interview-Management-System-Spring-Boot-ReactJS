package com.hiennguyen.ims.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.hiennguyen.ims.entities.Position;

public interface IPositionRepository extends JpaRepository<Position, UUID>, JpaSpecificationExecutor<Position>{
    Position findByTitle(String title);
}
