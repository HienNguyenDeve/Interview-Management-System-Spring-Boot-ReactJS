package com.hiennguyen.ims.services.interfaces;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import com.hiennguyen.ims.dtos.candidate.CandidateBaseDTO;
import com.hiennguyen.ims.dtos.candidate.CandidateCreateUpdateDTO;
import com.hiennguyen.ims.dtos.candidate.CandidateMasterDTO;
import com.hiennguyen.ims.dtos.candidate.CandidateSearchDTO;

public interface ICandidateService {
    List<CandidateBaseDTO> findAll();

    List<CandidateMasterDTO> findByName(String keyword);

    Page<CandidateMasterDTO> findPaginated(CandidateSearchDTO searchDTO);

    CandidateMasterDTO findById(UUID id);

    CandidateMasterDTO create(CandidateCreateUpdateDTO roleDTO);

    CandidateMasterDTO update(UUID id, CandidateCreateUpdateDTO roleDTO);

    boolean delete(UUID id);
}
