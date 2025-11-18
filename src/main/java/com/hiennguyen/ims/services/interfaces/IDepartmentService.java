package com.hiennguyen.ims.services.interfaces;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;

import com.hiennguyen.ims.dtos.department.DepartmentBaseDTO;
import com.hiennguyen.ims.dtos.department.DepartmentCreateUpdateDTO;
import com.hiennguyen.ims.dtos.department.DepartmentMasterDTO;
import com.hiennguyen.ims.dtos.department.DepartmentSearchDTO;

public interface IDepartmentService {
    List<DepartmentBaseDTO> findAll();

    List<DepartmentMasterDTO> findByName(String keyword);

    Page<DepartmentMasterDTO> findPaginated(DepartmentSearchDTO searchDTO);

    DepartmentMasterDTO findById(UUID id);

    DepartmentMasterDTO create(DepartmentCreateUpdateDTO departmentDTO);

    DepartmentMasterDTO update(UUID id, DepartmentCreateUpdateDTO departmentDTO);

    boolean delete(UUID id);
}
