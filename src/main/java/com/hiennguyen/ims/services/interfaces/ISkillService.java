package com.hiennguyen.ims.services.interfaces;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import com.hiennguyen.ims.dtos.skill.SkillBaseDTO;
import com.hiennguyen.ims.dtos.skill.SkillCreateUpdateDTO;
import com.hiennguyen.ims.dtos.skill.SkillMasterDTO;
import com.hiennguyen.ims.dtos.skill.SkillSearchDTO;

public interface ISkillService {
    List<SkillBaseDTO> findAll();

    List<SkillMasterDTO> findByName(String keyword);

    Page<SkillMasterDTO> findPaginated(SkillSearchDTO searchDTO);

    SkillMasterDTO findById(UUID id);

    SkillMasterDTO create(SkillCreateUpdateDTO skillDTO);

    SkillMasterDTO update(UUID id, SkillCreateUpdateDTO skillDTO);

    boolean delete(UUID id);
}
