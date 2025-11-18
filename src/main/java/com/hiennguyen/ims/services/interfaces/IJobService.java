package com.hiennguyen.ims.services.interfaces;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import com.hiennguyen.ims.dtos.job.JobBaseDTO;
import com.hiennguyen.ims.dtos.job.JobCreateUpdateDTO;
import com.hiennguyen.ims.dtos.job.JobMasterDTO;
import com.hiennguyen.ims.dtos.job.JobSearchDTO;

public interface IJobService {
    List<JobBaseDTO> findAll();

    List<JobMasterDTO> findByName(String keyword);

    Page<JobMasterDTO> findPaginated(JobSearchDTO searchDTO);

    JobMasterDTO findById(UUID id);

    JobMasterDTO create(JobCreateUpdateDTO jobDTO);

    JobMasterDTO update(UUID id, JobCreateUpdateDTO jobDTO);

    boolean delete(UUID id);
}
