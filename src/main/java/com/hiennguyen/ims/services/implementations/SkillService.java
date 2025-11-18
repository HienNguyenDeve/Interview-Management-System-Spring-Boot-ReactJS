package com.hiennguyen.ims.services.implementations;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hiennguyen.ims.dtos.skill.SkillBaseDTO;
import com.hiennguyen.ims.dtos.skill.SkillCreateUpdateDTO;
import com.hiennguyen.ims.dtos.skill.SkillMasterDTO;
import com.hiennguyen.ims.dtos.skill.SkillSearchDTO;
import com.hiennguyen.ims.entities.Skill;
import com.hiennguyen.ims.mapper.ISkillMapper;
import com.hiennguyen.ims.repository.ISkillRepository;
import com.hiennguyen.ims.services.interfaces.ISkillService;

@Service
@Transactional
public class SkillService implements ISkillService{
    @Autowired
    private ISkillRepository skillRepository;

    @Autowired
    private ISkillMapper skillMapper;

    @Override
    public List<SkillBaseDTO> findAll() {
        var skills = skillRepository.findAll();
        return skills.stream().map(skillMapper::toBaseDTO).toList();
    }

    @Override
    public List<SkillMasterDTO> findByName(String keyword) {
        Specification<Skill> specification = buildKeywordSpecification(keyword);
        var skills = skillRepository.findAll(specification);
        return skills.stream().map(skillMapper::toMasterDTO).toList();
    }

    private Specification<Skill> buildKeywordSpecification(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return null;
        }
        return (root, query, cb) -> cb.or(
            cb.like(cb.lower(root.get("name")), 
                "%" + keyword.toLowerCase() + "%"),
            cb.like(cb.lower(root.get("description")), 
                "%" + keyword.toLowerCase() + "%")
        );
    }

    @Override
    public Page<SkillMasterDTO> findPaginated(SkillSearchDTO searchDTO) {
        Specification<Skill> specification = buildKeywordSpecification(searchDTO.getKeyword());
        var skills = skillRepository.findAll(specification, searchDTO.toPageable());
        return skills.map(skillMapper::toMasterDTO);
    }

    @Override
    public SkillMasterDTO findById(UUID id) {
        var skill = skillRepository.findById(id).orElseThrow(() 
            -> new IllegalArgumentException("Skill not found"));
        return skillMapper.toMasterDTO(skill);
    }

    @Override
    public SkillMasterDTO create(SkillCreateUpdateDTO skillDTO) {
        // Check skillDTO
        if (skillDTO == null) {
            throw new IllegalArgumentException("Skill is null");
        }

        // Check existingSkill
        var existingSkill = skillRepository.findByName(skillDTO.getName());
        if (existingSkill != null) {
            throw new IllegalArgumentException("Skill already exists");
        }

        // Save
        var skill = skillMapper.toEntity(skillDTO);
        skill = skillRepository.save(skill);
        return skillMapper.toMasterDTO(skill);
    }

    @Override
    public SkillMasterDTO update(UUID id, SkillCreateUpdateDTO skillDTO) {
        // Check skillDTO
        if (skillDTO == null) {
            throw new IllegalArgumentException("Skill is null");
        }

        // Check existing name of skill
        var existingSkill = skillRepository.findByName(skillDTO.getName());
        if (existingSkill != null && !existingSkill.getId().equals(id)) {
            throw new IllegalArgumentException("Skill already exists");
        }

        // Check existing Skill
        var skill = skillRepository.findById(id).orElseThrow(() 
            -> new IllegalArgumentException("Skill not found"));

        // Update
        skillMapper.updateEntity(skillDTO, skill);
        skill.setId(id);
        skillRepository.save(skill);
        return skillMapper.toMasterDTO(skill);
    }

    @Override
    public boolean delete(UUID id) {
        var skill = skillRepository.findById(id).orElseThrow(()
        -> new IllegalArgumentException("Skill not found"));
        skillRepository.delete(skill);
        return !skillRepository.existsById(id);
    }
    
}
