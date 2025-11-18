package com.hiennguyen.ims.services.implementations;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hiennguyen.ims.dtos.level.LevelBaseDTO;
import com.hiennguyen.ims.dtos.level.LevelCreateUpdateDTO;
import com.hiennguyen.ims.dtos.level.LevelMasterDTO;
import com.hiennguyen.ims.dtos.level.LevelSearchDTO;
import com.hiennguyen.ims.entities.Level;
import com.hiennguyen.ims.mapper.ILevelMapper;
import com.hiennguyen.ims.repository.ILevelRepository;
import com.hiennguyen.ims.services.interfaces.ILevelService;

@Service
@Transactional
public class LevelService implements ILevelService{
    @Autowired
    private ILevelRepository levelRepository;

    @Autowired
    private ILevelMapper levelMapper;

    @Override
    public List<LevelBaseDTO> findAll() {
        var levels = levelRepository.findAll();
        return levels.stream().map(levelMapper::toBaseDTO).toList();
    }

    @Override
    public List<LevelMasterDTO> findByName(String keyword) {
        Specification<Level> specification = buildKeywordSpecification(keyword);
        var levels = levelRepository.findAll(specification);
        return levels.stream().map(levelMapper::toMasterDTO).toList();
    }

    private Specification<Level> buildKeywordSpecification(String keyword) {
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
    public Page<LevelMasterDTO> findPaginated(LevelSearchDTO searchDTO) {
        Specification<Level> specification = buildKeywordSpecification(searchDTO.getKeyword());
        var levels = levelRepository.findAll(specification, searchDTO.toPageable());
        return levels.map(levelMapper::toMasterDTO);
    }

    @Override
    public LevelMasterDTO findById(UUID id) {
        var level = levelRepository.findById(id).orElseThrow(() 
            -> new IllegalArgumentException("Level not found"));
        return levelMapper.toMasterDTO(level);
    }

    @Override
    public LevelMasterDTO create(LevelCreateUpdateDTO levelDTO) {
        // Check levelDTO
        if (levelDTO == null) {
            throw new IllegalArgumentException("Level is null");
        }

        // Check existingLevel
        var existingLevel = levelRepository.findByTitle(levelDTO.getTitle());
        if (existingLevel != null) {
            throw new IllegalArgumentException("Level already exists");
        }

        // Save
        var level = levelMapper.toEntity(levelDTO);
        level = levelRepository.save(level);
        return levelMapper.toMasterDTO(level);
    }

    @Override
    public LevelMasterDTO update(UUID id, LevelCreateUpdateDTO levelDTO) {
        // Check levelDTO
        if (levelDTO == null) {
            throw new IllegalArgumentException("Level is null");
        }

        // Check existing name of level
        var existingLevel = levelRepository.findByTitle(levelDTO.getTitle());
        if (existingLevel != null && !existingLevel.getId().equals(id)) {
            throw new IllegalArgumentException("Level already exists");
        }

        // Check existing Level
        var level = levelRepository.findById(id).orElseThrow(() 
            -> new IllegalArgumentException("Level not found"));

        // Update
        levelMapper.updateEntity(levelDTO, level);
        level.setId(id);
        levelRepository.save(level);
        return levelMapper.toMasterDTO(level);
    }

    @Override
    public boolean delete(UUID id) {
        var level = levelRepository.findById(id).orElseThrow(()
        -> new IllegalArgumentException("Level not found"));
        levelRepository.delete(level);
        return !levelRepository.existsById(id);
    }
    
}
