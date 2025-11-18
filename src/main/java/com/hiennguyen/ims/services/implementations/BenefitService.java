package com.hiennguyen.ims.services.implementations;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hiennguyen.ims.dtos.benefit.BenefitBaseDTO;
import com.hiennguyen.ims.dtos.benefit.BenefitCreateUpdateDTO;
import com.hiennguyen.ims.dtos.benefit.BenefitMasterDTO;
import com.hiennguyen.ims.dtos.benefit.BenefitSearchDTO;
import com.hiennguyen.ims.entities.Benefit;
import com.hiennguyen.ims.mapper.IBenefitMapper;
import com.hiennguyen.ims.repository.IBenefitRepository;
import com.hiennguyen.ims.services.interfaces.IBenefitService;

@Service
@Transactional
public class BenefitService implements IBenefitService{
    @Autowired
    private IBenefitRepository benefitRepository;

    @Autowired
    private IBenefitMapper benefitMapper;

    @Override
    public List<BenefitBaseDTO> findAll() {
        var benefits = benefitRepository.findAll();
        return benefits.stream().map(benefitMapper::toBaseDTO).toList();
    }

    @Override
    public List<BenefitMasterDTO> findByName(String keyword) {
        Specification<Benefit> specification = buildKeywordSpecification(keyword);
        var benefits = benefitRepository.findAll(specification);
        return benefits.stream().map(benefitMapper::toMasterDTO).toList();
    }

    private Specification<Benefit> buildKeywordSpecification(String keyword) {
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
    public Page<BenefitMasterDTO> findPaginated(BenefitSearchDTO searchDTO) {
        Specification<Benefit> specification = buildKeywordSpecification(searchDTO.getKeyword());
        var benefits = benefitRepository.findAll(specification, searchDTO.toPageable());
        return benefits.map(benefitMapper::toMasterDTO);
    }

    @Override
    public BenefitMasterDTO findById(UUID id) {
        var benefit = benefitRepository.findById(id).orElseThrow(() 
            -> new IllegalArgumentException("Benefit not found"));
        return benefitMapper.toMasterDTO(benefit);
    }

    @Override
    public BenefitMasterDTO create(BenefitCreateUpdateDTO benefitDTO) {
        // Check benefitDTO
        if (benefitDTO == null) {
            throw new IllegalArgumentException("Benefit is null");
        }

        // Check existingBenefit
        var existingBenefit = benefitRepository.findByTitle(benefitDTO.getTitle());
        if (existingBenefit != null) {
            throw new IllegalArgumentException("Benefit already exists");
        }

        // Save
        var benefit = benefitMapper.toEntity(benefitDTO);
        benefit = benefitRepository.save(benefit);
        return benefitMapper.toMasterDTO(benefit);
    }

    @Override
    public BenefitMasterDTO update(UUID id, BenefitCreateUpdateDTO benefitDTO) {
        // Check benefitDTO
        if (benefitDTO == null) {
            throw new IllegalArgumentException("Benefit is null");
        }

        // Check existing name of benefit
        var existingBenefit = benefitRepository.findByTitle(benefitDTO.getTitle());
        if (existingBenefit != null && !existingBenefit.getId().equals(id)) {
            throw new IllegalArgumentException("Benefit already exists");
        }

        // Check existing Benefit
        var benefit = benefitRepository.findById(id).orElseThrow(() 
            -> new IllegalArgumentException("Benefit not found"));

        // Update
        benefitMapper.updateEntity(benefitDTO, benefit);
        benefit.setId(id);
        benefitRepository.save(benefit);
        return benefitMapper.toMasterDTO(benefit);
    }

    @Override
    public boolean delete(UUID id) {
        var benefit = benefitRepository.findById(id).orElseThrow(()
        -> new IllegalArgumentException("Benefit not found"));
        benefitRepository.delete(benefit);
        return !benefitRepository.existsById(id);
    }
    
}
