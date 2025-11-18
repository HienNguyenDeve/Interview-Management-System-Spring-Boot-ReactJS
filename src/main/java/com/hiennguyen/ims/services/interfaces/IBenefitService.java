package com.hiennguyen.ims.services.interfaces;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import com.hiennguyen.ims.dtos.benefit.BenefitBaseDTO;
import com.hiennguyen.ims.dtos.benefit.BenefitCreateUpdateDTO;
import com.hiennguyen.ims.dtos.benefit.BenefitMasterDTO;
import com.hiennguyen.ims.dtos.benefit.BenefitSearchDTO;

public interface IBenefitService {
    List<BenefitBaseDTO> findAll();

    List<BenefitMasterDTO> findByName(String keyword);

    Page<BenefitMasterDTO> findPaginated(BenefitSearchDTO searchDTO);

    BenefitMasterDTO findById(UUID id);

    BenefitMasterDTO create(BenefitCreateUpdateDTO benefitDTO);

    BenefitMasterDTO update(UUID id, BenefitCreateUpdateDTO benefitDTO);

    boolean delete(UUID id);
}
