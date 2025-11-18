package com.hiennguyen.ims.services.implementations;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hiennguyen.ims.dtos.interview.InterviewBaseDTO;
import com.hiennguyen.ims.dtos.interview.InterviewCreateUpdateDTO;
import com.hiennguyen.ims.dtos.interview.InterviewMasterDTO;
import com.hiennguyen.ims.dtos.interview.InterviewSearchDTO;
import com.hiennguyen.ims.entities.Interview;
import com.hiennguyen.ims.entities.User;
import com.hiennguyen.ims.mapper.IInterviewMapper;
import com.hiennguyen.ims.repository.ICandidateRepository;
import com.hiennguyen.ims.repository.IInterviewRepository;
import com.hiennguyen.ims.repository.IJobRepository;
import com.hiennguyen.ims.repository.IUserRepository;
import com.hiennguyen.ims.services.interfaces.IInterviewService;

@Service
@Transactional
public class InterviewService implements IInterviewService{
    @Autowired
    private IInterviewRepository interviewRepository;

    @Autowired
    private IInterviewMapper interviewMapper;

    @Autowired
    private IUserRepository recruiterRepository;

    @Autowired
    private ICandidateRepository candidateRepository;

    @Autowired
    private IJobRepository jobRepository;

    @Autowired
    private IUserRepository interviewerRepository;

    @Override
    public List<InterviewBaseDTO> findAll() {
        var interviews = interviewRepository.findAll();
        return interviews.stream().map(interviewMapper::toBaseDTO).toList();
    }

    @Override
    public List<InterviewMasterDTO> findByName(String keyword) {
        Specification<Interview> specification = buildKeywordSpecification(keyword);
        var interviews = interviewRepository.findAll(specification);
        return interviews.stream().map(interviewMapper::toMasterDTO).toList();
    }

    private Specification<Interview> buildKeywordSpecification(String keyword) {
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
    public Page<InterviewMasterDTO> findPaginated(InterviewSearchDTO searchDTO) {
        Specification<Interview> specification = buildKeywordSpecification(searchDTO.getKeyword());

        if (specification == null) {
            specification = Specification.where(null);
        }

        // Filter by recruiterID
        if (searchDTO.getRecruiterId() != null) {
            specification = specification.and((root, query, cb) -> cb.equal(root
            .get("recruiter").get("id"), searchDTO.getRecruiterId()));
        }

        // Filter by candidate Id
        if (searchDTO.getCandidateId() != null) {
            specification = specification.and((root, query, cb) -> cb.equal(root
            .get("candidate").get("id"), searchDTO.getCandidateId()));
        }

        // Filter by job Id
        if (searchDTO.getJobId() != null) {
            specification = specification.and((root, query, cb) -> cb.equal(root.
            get("job").get("id"), searchDTO.getJobId()));
        }

        // Filter by interview Ids
        if (searchDTO.getInterviewerIds() != null && !searchDTO.getInterviewerIds().isEmpty()) {
            specification = specification.and((root, query, cb) -> root
                .join("interviewers").get("id")
                .in(searchDTO.getInterviewerIds()));
        }

        // Filter by startdate
        if (searchDTO.getStartDate() != null) {
            specification = specification.and((root, query, cb) -> cb.greaterThanOrEqualTo(
                root.get("startDate"), searchDTO.getStartDate()));
        }

        // Filter by enđate
        if (searchDTO.getEndDate() != null) {
            specification = specification.and((root, query, cb) -> cb.lessThanOrEqualTo(
                root.get("endDate"), searchDTO.getEndDate()));
        }

        // Filter by status
        if (searchDTO.getStatus() != null) {
            specification = specification.and((root, query, cb) -> cb.equal(
                root.get("status"), searchDTO.getStatus()));
        }

        // Filter by result
        if (searchDTO.getResult() != null) {
            specification = specification.and((root, query, cb) -> cb.equal(
                root.get("result"), searchDTO.getResult()));
        }

        var interviews = interviewRepository.findAll(specification, searchDTO.toPageable());
        return interviews.map(interviewMapper::toMasterDTO);
    }

    @Override
    public InterviewMasterDTO findById(UUID id) {
        var interview = interviewRepository.findById(id).orElseThrow(() 
            -> new IllegalArgumentException("Interview not found"));
        return interviewMapper.toMasterDTO(interview);
    }

    @Override
    public InterviewMasterDTO create(InterviewCreateUpdateDTO interviewDTO) {
        // Check interviewDTO
        if (interviewDTO == null) {
            throw new IllegalArgumentException("Interview is null");
        }

        // Check existingInterview
        var existingInterview = interviewRepository.findByTitle(interviewDTO.getTitle());
        if (existingInterview != null) {
            throw new IllegalArgumentException("Interview already exists");
        }

        // Check recruiter exist
        var recruiter = recruiterRepository.findById(interviewDTO.getRecruiterId())
            .orElseThrow(() -> new IllegalArgumentException("Recruiter not found"));

        // Check job exist
        var job = jobRepository.findById(interviewDTO.getJobId()).orElseThrow(()
            -> new IllegalArgumentException("Job not found"));

        // Check candidate exist
        var candidate = candidateRepository.findById(interviewDTO.getCandidateId())
            .orElseThrow(() -> new IllegalArgumentException("Candidate not found"));

        // Check interviewers
        var interviewers = interviewerRepository.findAllById(interviewDTO.getInterviewerIds());
        if (interviewers.size() != interviewDTO.getInterviewerIds().size()) {
            throw new IllegalArgumentException("Interview not found");
        }

        // Save
        var interview = interviewMapper.toEntity(interviewDTO);
        interview.setRecruiter(recruiter);
        interview.setCandidate(candidate);
        interview.setJob(job);
        interview.setInterviewers(Set.copyOf(interviewers));
        interview = interviewRepository.save(interview);
        return interviewMapper.toMasterDTO(interview);
    }

    @Override
    public InterviewMasterDTO update(UUID id, InterviewCreateUpdateDTO interviewDTO) {
        // Check interviewDTO
        if (interviewDTO == null) {
            throw new IllegalArgumentException("Interview is null");
        }

        // Check existing name of interview
        var existingInterview = interviewRepository.findByTitle(interviewDTO.getTitle());
        if (existingInterview != null && !existingInterview.getId().equals(id)) {
            throw new IllegalArgumentException("Interview already exists");
        }

        // Check existing Interview
        var interview = interviewRepository.findById(id).orElseThrow(() 
            -> new IllegalArgumentException("Interview not found"));
        
        // Check recruiter exist
        var recruiter = recruiterRepository.findById(interviewDTO.getRecruiterId())
            .orElseThrow(() -> new IllegalArgumentException("Recruiter not found"));

        // Check job exist
        var job = jobRepository.findById(interviewDTO.getJobId()).orElseThrow(()
            -> new IllegalArgumentException("Job not found"));

        // Check candidate exist
        var candidate = candidateRepository.findById(interviewDTO.getCandidateId())
            .orElseThrow(() -> new IllegalArgumentException("Candidate not found"));

        // Check interviewers
        var interviewers = interviewerRepository.findAllById(interviewDTO.getInterviewerIds());
        if (interviewers.size() != interviewDTO.getInterviewerIds().size()) {
            throw new IllegalArgumentException("Interview not found");
        }

        Set<User> interviewersCopy = new HashSet<>(interview.getInterviewers());
        // Remove interviewers that are not in the new list
        interviewersCopy.removeIf(interviewer -> !interviewers.contains(interviewer));
        interviewersCopy.addAll(interviewers);

        // Update
        interviewMapper.updateEntity(interviewDTO, interview);
        interview.setId(id);
        interview.setJob(job);
        interview.setCandidate(candidate);
        interview.setRecruiter(recruiter);
        // Add new interviewers
        interview.setInterviewers(interviewersCopy);
        interview = interviewRepository.save(interview);
        return interviewMapper.toMasterDTO(interview);
    }

    @Override
    public boolean delete(UUID id) {
        var interview = interviewRepository.findById(id).orElseThrow(()
        -> new IllegalArgumentException("Interview not found"));
        interviewRepository.delete(interview);
        return !interviewRepository.existsById(id);
    }
    
}
