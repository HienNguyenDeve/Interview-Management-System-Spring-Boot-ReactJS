package com.hiennguyen.ims.services.implementations;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hiennguyen.ims.dtos.department.DepartmentBaseDTO;
import com.hiennguyen.ims.dtos.department.DepartmentCreateUpdateDTO;
import com.hiennguyen.ims.dtos.department.DepartmentMasterDTO;
import com.hiennguyen.ims.dtos.department.DepartmentSearchDTO;
import com.hiennguyen.ims.entities.Department;
import com.hiennguyen.ims.mapper.IDepartmentMapper;
import com.hiennguyen.ims.repository.IDepartmentRepository;
import com.hiennguyen.ims.services.interfaces.IDepartmentService;

@Service
@Transactional
public class DepartmentService implements IDepartmentService{
    @Autowired
    private IDepartmentRepository departmentRepository;

    @Autowired
    private IDepartmentMapper departmentMapper;

    @Override
    public List<DepartmentBaseDTO> findAll() {
        var departments = departmentRepository.findAll();
        return departments.stream().map(departmentMapper::toBaseDTO).toList();
    }

    @Override
    public List<DepartmentMasterDTO> findByName(String keyword) {
        Specification<Department> specification = buildKeywordSpecification(keyword);
        var departments = departmentRepository.findAll(specification);
        return departments.stream().map(departmentMapper::toMasterDTO).toList();
    }

    private Specification<Department> buildKeywordSpecification(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return null;
        }
        return (root, query, cb) -> cb.or(
            cb.like(cb.lower(root.get("name")), 
                "%" + keyword.toLowerCase() + "%"),
            cb.like(cb.lower(root.get("description")), 
                "%" + keyword.toLowerCase() + "%")
        );
    }

    @Override
    public Page<DepartmentMasterDTO> findPaginated(DepartmentSearchDTO searchDTO) {
        Specification<Department> specification = buildKeywordSpecification(searchDTO.getKeyword());
        var departments = departmentRepository.findAll(specification, searchDTO.toPageable());
        return departments.map(departmentMapper::toMasterDTO);
    }

    @Override
    public DepartmentMasterDTO findById(UUID id) {
        var department = departmentRepository.findById(id).orElseThrow(() 
            -> new IllegalArgumentException("Department not found"));
        return departmentMapper.toMasterDTO(department);
    }

    @Override
    public DepartmentMasterDTO create(DepartmentCreateUpdateDTO departmentDTO) {
        // Check departmentDTO
        if (departmentDTO == null) {
            throw new IllegalArgumentException("Department is null");
        }

        // Check existingDepartment
        var existingDepartment = departmentRepository.findByName(departmentDTO.getName());
        if (existingDepartment != null) {
            throw new IllegalArgumentException("Department already exists");
        }

        // Save
        var department = departmentMapper.toEntity(departmentDTO);
        department = departmentRepository.save(department);
        return departmentMapper.toMasterDTO(department);
    }

    @Override
    public DepartmentMasterDTO update(UUID id, DepartmentCreateUpdateDTO departmentDTO) {
        // Check departmentDTO
        if (departmentDTO == null) {
            throw new IllegalArgumentException("Department is null");
        }

        // Check existing name of department
        var existingDepartment = departmentRepository.findByName(departmentDTO.getName());
        if (existingDepartment != null && !existingDepartment.getId().equals(id)) {
            throw new IllegalArgumentException("Department already exists");
        }

        // Check existing Department
        var department = departmentRepository.findById(id).orElseThrow(() 
            -> new IllegalArgumentException("Department not found"));

        // Update
        departmentMapper.updateEntity(departmentDTO, department);
        department.setId(id);
        departmentRepository.save(department);
        return departmentMapper.toMasterDTO(department);
    }

    @Override
    public boolean delete(UUID id) {
        var department = departmentRepository.findById(id).orElseThrow(()
        -> new IllegalArgumentException("Department not found"));
        departmentRepository.delete(department);
        return !departmentRepository.existsById(id);
    }
    
}
