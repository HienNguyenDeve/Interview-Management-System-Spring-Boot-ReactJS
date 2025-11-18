package com.hiennguyen.ims.services.implementations;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hiennguyen.ims.dtos.candidate.CandidateBaseDTO;
import com.hiennguyen.ims.dtos.candidate.CandidateCreateUpdateDTO;
import com.hiennguyen.ims.dtos.candidate.CandidateMasterDTO;
import com.hiennguyen.ims.dtos.candidate.CandidateSearchDTO;
import com.hiennguyen.ims.entities.Candidate;
import com.hiennguyen.ims.entities.Skill;
import com.hiennguyen.ims.mapper.ICandidateMapper;
import com.hiennguyen.ims.repository.ICandidateRepository;
import com.hiennguyen.ims.repository.IPositionRepository;
import com.hiennguyen.ims.repository.ISkillRepository;
import com.hiennguyen.ims.repository.IUserRepository;
import com.hiennguyen.ims.services.interfaces.ICandidateService;

@Service
@Transactional
public class CandidateService implements ICandidateService{
    @Autowired
    private ICandidateRepository candidateRepository;

    @Autowired
    private ICandidateMapper candidateMapper;

    @Autowired
    private IUserRepository recruiterRepository;

    @Autowired
    private ISkillRepository skillRepository;

    @Autowired
    private IPositionRepository positionRepository;

    @Override
    public List<CandidateBaseDTO> findAll() {
        var candidates = candidateRepository.findAll();
        return candidates.stream().map(candidateMapper::toBaseDTO).toList();
    }

    @Override
    public List<CandidateMasterDTO> findByName(String keyword) {
        Specification<Candidate> specification = buildKeywordSpecification(keyword);
        var candidates = candidateRepository.findAll(specification);
        return candidates.stream().map(candidateMapper::toMasterDTO).toList();
    }

    private Specification<Candidate> buildKeywordSpecification(String keyword) {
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
    public Page<CandidateMasterDTO> findPaginated(CandidateSearchDTO searchDTO) {
        Specification<Candidate> specification = buildKeywordSpecification(searchDTO.getKeyword());
        if (specification == null) {
            specification = Specification.where(null);
        }

        // Filter by position
        if (searchDTO.getPositionId() != null) {
            specification = specification.and((root, query, cb) -> cb.equal(root
                .get("position").get("id"), searchDTO.getPositionId()));
        }

        // Filter by recruiter
        if (searchDTO.getRecruiterId() != null) {
            specification = specification.and((root, query, cb) -> cb.equal(root
                .get("recruiter").get("id"), searchDTO.getRecruiterId()));
        }

        // Filter by yearsOfExprience
        if (searchDTO.getYearsOfExprience() != null) {
            specification = specification.and((root, query, cb) -> cb.greaterThanOrEqualTo(root
                .get("yearsOfExperience"), searchDTO.getYearsOfExprience()));
        }

        // Filter by level
        if (searchDTO.getHighestLevel() != null) {
            specification = specification.and((root, query, cb) -> cb.equal(root
                .get("highestLevel"), searchDTO.getHighestLevel()));
        }

        // Filter by status
        if (searchDTO.getCandidateStatus() != null) {
            specification = specification.and((root, query, cb) -> cb.equal(root
                .get("status"), searchDTO.getCandidateStatus()));
        }

        // Filter by gender
        if (searchDTO.getGender() != null) {
            specification = specification.and((root, query, cb) -> cb.equal(root
                .get("gender"), searchDTO.getGender()));
        }

        // Filter by isActive
        if (searchDTO.getIsActive() != null) {
            specification = specification.and((root, query, cb) -> cb.equal(root
                .get("isActive"), searchDTO.getIsActive()));
        }

        // Filter by skills
        if (!searchDTO.getSkillId().isEmpty()) {
            specification = specification.and((root, query, cb) -> root.join("skills")
                .get("id").in(searchDTO.getSkillId()));
        }
        
        var candidates = candidateRepository.findAll(specification, searchDTO.toPageable());
        return candidates.map(candidateMapper::toMasterDTO);
    }

    @Override
    public CandidateMasterDTO findById(UUID id) {
        var candidate = candidateRepository.findById(id).orElseThrow(() 
            -> new IllegalArgumentException("Candidate not found"));
        return candidateMapper.toMasterDTO(candidate);
    }

    @Override
    public CandidateMasterDTO create(CandidateCreateUpdateDTO candidateDTO) {
        // Check candidateDTO
        if (candidateDTO == null) {
            throw new IllegalArgumentException("Candidate is null");
        }

        // Check existingCandidate
        var existingCandidate = candidateRepository.findByEmailOrPhoneNumber(
                candidateDTO.getEmail(), candidateDTO.getPhoneNumber());
        if (existingCandidate != null) {
            if (existingCandidate.getEmail().equals(candidateDTO.getEmail())) {
                throw new IllegalArgumentException("Candidate with this email already exists");
            } else {
                throw new IllegalArgumentException("Candidate with this phone number already exists");
            }
        }

        // Check recruiter exists
        var recruiter = recruiterRepository.findById(candidateDTO.getRecruiterId())
                .orElseThrow(() -> new IllegalArgumentException("Recruiter not found"));

        // Check skill exists
        var skills = skillRepository.findAllById(candidateDTO.getSkillIds());
        if (skills.size() != candidateDTO.getSkillIds().size()) {
            throw new IllegalArgumentException("Skill not found");
        }

        // Check position exists
        var position = positionRepository.findById(candidateDTO.getPositionId())
                .orElseThrow(() -> new IllegalArgumentException("Position not found"));

        // Save
        var candidate = candidateMapper.toEntity(candidateDTO);
        candidate.setRecruiter(recruiter);
        candidate.setSkills(Set.copyOf(skills));
        candidate.setPosition(position);
        candidate = candidateRepository.save(candidate);
        return candidateMapper.toMasterDTO(candidate);
    }

    @Override
    public CandidateMasterDTO update(UUID id, CandidateCreateUpdateDTO candidateDTO) {
        // Check candidateDTO
        if (candidateDTO == null) {
            throw new IllegalArgumentException("Candidate is null");
        }

        // Check existing name of candidate
        var existingCandidate = candidateRepository.findByEmailOrPhoneNumber(
            candidateDTO.getEmail(), candidateDTO.getPhoneNumber());
        if (existingCandidate != null && !existingCandidate.getId().equals(id)) {
            throw new IllegalArgumentException("Candidate already exists");
        }

        // Check existing Candidate
        var candidate = candidateRepository.findById(id).orElseThrow(() 
            -> new IllegalArgumentException("Candidate not found"));

        // Check recruiter exists
        var recruiter = recruiterRepository.findById(candidateDTO.getRecruiterId())
                .orElseThrow(() -> new IllegalArgumentException("Recruiter not found"));

        // Check position exists
        var position = positionRepository.findById(candidateDTO.getPositionId())
                .orElseThrow(() -> new IllegalArgumentException("Position not found"));

        // Check skills exists
        var skills = skillRepository.findAllById(candidateDTO.getSkillIds());
        if (skills.size() != candidateDTO.getSkillIds().size()) {
            throw new IllegalArgumentException("Skill not found");
        }
        Set<Skill> mutableSkills = new HashSet<>(candidate.getSkills());
        mutableSkills.removeIf(role -> !skills.contains(role));
        mutableSkills.addAll(skills);

        // Update
        candidateMapper.updateEntity(candidateDTO, candidate);
        candidate.setId(id);
        candidate.setRecruiter(recruiter);
        candidate.setPosition(position);
        candidate.setSkills(mutableSkills);
        candidate = candidateRepository.save(candidate);
        return candidateMapper.toMasterDTO(candidate);
    }

    @Override
    public boolean delete(UUID id) {
        var candidate = candidateRepository.findById(id).orElseThrow(()
        -> new IllegalArgumentException("Candidate not found"));
        candidateRepository.delete(candidate);
        return !candidateRepository.existsById(id);
    }
    
}
