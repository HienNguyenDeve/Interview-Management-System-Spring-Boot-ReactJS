package com.hiennguyen.ims.services.implementations;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hiennguyen.ims.dtos.position.PositionBaseDTO;
import com.hiennguyen.ims.dtos.position.PositionCreateUpdateDTO;
import com.hiennguyen.ims.dtos.position.PositionMasterDTO;
import com.hiennguyen.ims.dtos.position.PositionSearchDTO;
import com.hiennguyen.ims.entities.Position;
import com.hiennguyen.ims.mapper.IPositionMapper;
import com.hiennguyen.ims.repository.IPositionRepository;
import com.hiennguyen.ims.services.interfaces.IPositionService;

@Service
@Transactional
public class PositionService implements IPositionService{
    @Autowired
    private IPositionRepository positionRepository;

    @Autowired
    private IPositionMapper positionMapper;

    @Override
    public List<PositionBaseDTO> findAll() {
        var positions = positionRepository.findAll();
        return positions.stream().map(positionMapper::toBaseDTO).toList();
    }

    @Override
    public List<PositionMasterDTO> findByName(String keyword) {
        Specification<Position> specification = buildKeywordSpecification(keyword);
        var positions = positionRepository.findAll(specification);
        return positions.stream().map(positionMapper::toMasterDTO).toList();
    }

    private Specification<Position> buildKeywordSpecification(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return null;
        }
        return (root, query, cb) -> cb.or(
            cb.like(cb.lower(root.get("title")), 
                "%" + keyword.toLowerCase() + "%"),
            cb.like(cb.lower(root.get("description")), 
                "%" + keyword.toLowerCase() + "%")
        );
    }

    @Override
    public Page<PositionMasterDTO> findPaginated(PositionSearchDTO searchDTO) {
        Specification<Position> specification = buildKeywordSpecification(searchDTO.getKeyword());
        var positions = positionRepository.findAll(specification, searchDTO.toPageable());
        return positions.map(positionMapper::toMasterDTO);
    }

    @Override
    public PositionMasterDTO findById(UUID id) {
        var position = positionRepository.findById(id).orElseThrow(() 
            -> new IllegalArgumentException("Position not found"));
        return positionMapper.toMasterDTO(position);
    }

    @Override
    public PositionMasterDTO create(PositionCreateUpdateDTO positionDTO) {
        // Check positionDTO
        if (positionDTO == null) {
            throw new IllegalArgumentException("Position is null");
        }

        // Check existingPosition
        var existingPosition = positionRepository.findByTitle(positionDTO.getTitle());
        if (existingPosition != null) {
            throw new IllegalArgumentException("Position already exists");
        }

        // Save
        var position = positionMapper.toEntity(positionDTO);
        position = positionRepository.save(position);
        return positionMapper.toMasterDTO(position);
    }

    @Override
    public PositionMasterDTO update(UUID id, PositionCreateUpdateDTO positionDTO) {
        // Check positionDTO
        if (positionDTO == null) {
            throw new IllegalArgumentException("Position is null");
        }

        // Check existing name of position
        var existingPosition = positionRepository.findByTitle(positionDTO.getTitle());
        if (existingPosition != null && !existingPosition.getId().equals(id)) {
            throw new IllegalArgumentException("Position already exists");
        }

        // Check existing Position
        var position = positionRepository.findById(id).orElseThrow(() 
            -> new IllegalArgumentException("Position not found"));

        // Update
        positionMapper.updateEntity(positionDTO, position);
        position.setId(id);
        positionRepository.save(position);
        return positionMapper.toMasterDTO(position);
    }

    @Override
    public boolean delete(UUID id) {
        var position = positionRepository.findById(id).orElseThrow(()
        -> new IllegalArgumentException("Position not found"));
        positionRepository.delete(position);
        return !positionRepository.existsById(id);
    }
    
}
