package com.hiennguyen.ims.services.interfaces;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import com.hiennguyen.ims.dtos.level.LevelBaseDTO;
import com.hiennguyen.ims.dtos.level.LevelCreateUpdateDTO;
import com.hiennguyen.ims.dtos.level.LevelMasterDTO;
import com.hiennguyen.ims.dtos.level.LevelSearchDTO;

public interface ILevelService {
    List<LevelBaseDTO> findAll();

    List<LevelMasterDTO> findByName(String keyword);

    Page<LevelMasterDTO> findPaginated(LevelSearchDTO searchDTO);

    LevelMasterDTO findById(UUID id);

    LevelMasterDTO create(LevelCreateUpdateDTO levelDTO);

    LevelMasterDTO update(UUID id, LevelCreateUpdateDTO levelDTO);

    boolean delete(UUID id);
}
