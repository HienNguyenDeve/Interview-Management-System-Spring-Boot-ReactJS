package com.hiennguyen.ims.services.interfaces;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import com.hiennguyen.ims.dtos.role.RoleBaseDTO;
import com.hiennguyen.ims.dtos.role.RoleCreateUpdateDTO;
import com.hiennguyen.ims.dtos.role.RoleMasterDTO;
import com.hiennguyen.ims.dtos.role.RoleSearchDTO;

public interface IRoleService {
    List<RoleBaseDTO> findAll();

    List<RoleMasterDTO> findByName(String keyword);

    Page<RoleMasterDTO> findPaginated(RoleSearchDTO searchDTO);

    RoleMasterDTO findById(UUID id);

    RoleMasterDTO create(RoleCreateUpdateDTO roleDTO);

    RoleMasterDTO update(UUID id, RoleCreateUpdateDTO roleDTO);

    boolean delete(UUID id);
}
