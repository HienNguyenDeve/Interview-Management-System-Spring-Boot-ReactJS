package com.hiennguyen.ims.services.interfaces;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import com.hiennguyen.ims.dtos.position.PositionBaseDTO;
import com.hiennguyen.ims.dtos.position.PositionCreateUpdateDTO;
import com.hiennguyen.ims.dtos.position.PositionMasterDTO;
import com.hiennguyen.ims.dtos.position.PositionSearchDTO;

public interface IPositionService {
    List<PositionBaseDTO> findAll();

    List<PositionMasterDTO> findByName(String keyword);

    Page<PositionMasterDTO> findPaginated(PositionSearchDTO searchDTO);

    PositionMasterDTO findById(UUID id);

    PositionMasterDTO create(PositionCreateUpdateDTO positionDTO);

    PositionMasterDTO update(UUID id, PositionCreateUpdateDTO positionDTO);

    boolean delete(UUID id);
}
