package com.hiennguyen.ims.services.interfaces;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;

import com.hiennguyen.ims.dtos.interview.InterviewBaseDTO;
import com.hiennguyen.ims.dtos.interview.InterviewCreateUpdateDTO;
import com.hiennguyen.ims.dtos.interview.InterviewMasterDTO;
import com.hiennguyen.ims.dtos.interview.InterviewSearchDTO;

public interface IInterviewService {
    List<InterviewBaseDTO> findAll();

    List<InterviewMasterDTO> findByName(String keyword);

    Page<InterviewMasterDTO> findPaginated(InterviewSearchDTO searchDTO);

    InterviewMasterDTO findById(UUID id);

    InterviewMasterDTO create(InterviewCreateUpdateDTO interviewDTO);

    InterviewMasterDTO update(UUID id, InterviewCreateUpdateDTO interviewDTO);

    boolean delete(UUID id);
}
