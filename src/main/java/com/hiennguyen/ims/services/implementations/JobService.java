package com.hiennguyen.ims.services.implementations;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hiennguyen.ims.dtos.job.JobBaseDTO;
import com.hiennguyen.ims.dtos.job.JobCreateUpdateDTO;
import com.hiennguyen.ims.dtos.job.JobMasterDTO;
import com.hiennguyen.ims.dtos.job.JobSearchDTO;
import com.hiennguyen.ims.entities.Job;
import com.hiennguyen.ims.mapper.IJobMapper;
import com.hiennguyen.ims.repository.IBenefitRepository;
import com.hiennguyen.ims.repository.IJobRepository;
import com.hiennguyen.ims.repository.ILevelRepository;
import com.hiennguyen.ims.repository.ISkillRepository;
import com.hiennguyen.ims.services.interfaces.IJobService;

@Service
@Transactional
public class JobService implements IJobService{
    @Autowired
    private IJobRepository jobRepository;

    @Autowired
    private IJobMapper jobMapper;

    @Autowired
    private ISkillRepository skillRepository;

    @Autowired
    private ILevelRepository levelRepository;

    @Autowired
    private IBenefitRepository benefitRepository;

    @Override
    public List<JobBaseDTO> findAll() {
        var jobs = jobRepository.findAll();
        return jobs.stream().map(jobMapper::toBaseDTO).toList();
    }

    @Override
    public List<JobMasterDTO> findByName(String keyword) {
        Specification<Job> specification = buildKeywordSpecification(keyword);
        var jobs = jobRepository.findAll(specification);
        return jobs.stream().map(jobMapper::toMasterDTO).toList();
    }

    private Specification<Job> buildKeywordSpecification(String keyword) {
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
    public Page<JobMasterDTO> findPaginated(JobSearchDTO searchDTO) {
        Specification<Job> specification = buildKeywordSpecification(searchDTO.getKeyword());
        if (specification == null) {
            specification = Specification.where(null);
        }

        // Filter by Salary
        if (searchDTO.getSalaryFrom() != null) {
            specification = specification.and((root, query, cb) -> cb.equal(root
                .get("salaryFrom"), searchDTO.getSalaryFrom()));
        }

        // Filter by salaryTo
        if (searchDTO.getSalaryTo() != null) {
            specification = specification.and((root, query, cb) -> cb.equal(root
                .get("salaryTo"), searchDTO.getSalaryTo()));
        }

        // Filter by startDate
        if (searchDTO.getStartDate() != null) {
            specification = specification.and((root, query, cb) -> cb.equal(root
                .get("startDate"), searchDTO.getStartDate()));
        }

        // Filter by enddate
        if (searchDTO.getEndDate() != null) {
            specification = specification.and((root, query, cb) -> cb.equal(root
                .get("endDate"), searchDTO.getEndDate()));
        }

        // Filter by status
        if (searchDTO.getStatus() != null) {
            specification = specification.and((root, query, cb) -> cb.equal(root
                .get("status"), searchDTO.getStatus()));
        }

        // Filter by benefits
        if (!searchDTO.getBenefitIds().isEmpty()) {
            specification = specification.and((root, query, cb) -> root.join("benefits")
                .get("id").in(searchDTO.getBenefitIds()));
        }

        // Filter by levels
        if (!searchDTO.getLevelIds().isEmpty()) {
            specification = specification.and((root, query, cb) -> root.join("levels")
                .get("id").in(searchDTO.getLevelIds()));
        }

        // Filter by skills
        if (!searchDTO.getSkillIds().isEmpty()) {
            specification = specification.and((root, query, cb) -> root.join("skills")
                .get("id").in(searchDTO.getSkillIds()));
        }

        var jobs = jobRepository.findAll(specification, searchDTO.toPageable());
        return jobs.map(jobMapper::toMasterDTO);
    }

    @Override
    public JobMasterDTO findById(UUID id) {
        var job = jobRepository.findById(id).orElseThrow(() 
            -> new IllegalArgumentException("Job not found"));
        return jobMapper.toMasterDTO(job);
    }

    @Override
    public JobMasterDTO create(JobCreateUpdateDTO jobDTO) {
        // Check jobDTO
        if (jobDTO == null) {
            throw new IllegalArgumentException("Job is null");
        }

        // Check existingJob
        var existingJob = jobRepository.findByTitle(jobDTO.getTitle());
        if (existingJob != null) {
            throw new IllegalArgumentException("Job already exists");
        }

        // Check benefits exists
        var benefits = benefitRepository.findAllById(jobDTO.getBenefitIds());
        if (benefits.size() != jobDTO.getBenefitIds().size()) {
            throw new IllegalArgumentException("Benefit not found");
        }

        // Check levels exists
        var levels = levelRepository.findAllById(jobDTO.getBenefitIds());
        if (benefits.size() != jobDTO.getBenefitIds().size()) {
            throw new IllegalArgumentException("Benefit not found");
        }

        // Check skills exists
        var skills = skillRepository.findAllById(jobDTO.getBenefitIds());
        if (benefits.size() != jobDTO.getBenefitIds().size()) {
            throw new IllegalArgumentException("Benefit not found");
        }

        // Save
        var job = jobMapper.toEntity(jobDTO);
        job.setBenefits(Set.copyOf(benefits));
        job.setLevels(Set.copyOf(levels));
        job.setSkills(Set.copyOf(skills));
        job = jobRepository.save(job);
        return jobMapper.toMasterDTO(job);
    }

    @Override
    public JobMasterDTO update(UUID id, JobCreateUpdateDTO jobDTO) {
        // Check jobDTO
        if (jobDTO == null) {
            throw new IllegalArgumentException("Job is null");
        }

        // Check existing name of job
        var existingJob = jobRepository.findByTitle(jobDTO.getTitle());
        if (existingJob != null && !existingJob.getId().equals(id)) {
            throw new IllegalArgumentException("Job already exists");
        }

        // Check existing Job
        var job = jobRepository.findById(id).orElseThrow(() 
            -> new IllegalArgumentException("Job not found"));

        // Check benefits exists
        var benefits = benefitRepository.findAllById(jobDTO.getBenefitIds());
        if (benefits.size() != jobDTO.getBenefitIds().size()) {
            throw new IllegalArgumentException("Benefit not found");
        }

        // Check levels exists
        var levels = levelRepository.findAllById(jobDTO.getBenefitIds());
        if (benefits.size() != jobDTO.getBenefitIds().size()) {
            throw new IllegalArgumentException("Benefit not found");
        }

        // Check skills exists
        var skills = skillRepository.findAllById(jobDTO.getBenefitIds());
        if (benefits.size() != jobDTO.getBenefitIds().size()) {
            throw new IllegalArgumentException("Benefit not found");
        }

        // Update
        jobMapper.updateEntity(jobDTO, job);
        job.setId(id);
        job.setBenefits(Set.copyOf(benefits));
        job.setLevels(Set.copyOf(levels));
        job.setSkills(Set.copyOf(skills));
        jobRepository.save(job);
        return jobMapper.toMasterDTO(job);
    }

    @Override
    public boolean delete(UUID id) {
        var job = jobRepository.findById(id).orElseThrow(()
        -> new IllegalArgumentException("Job not found"));
        jobRepository.delete(job);
        return !jobRepository.existsById(id);
    }
    
}
