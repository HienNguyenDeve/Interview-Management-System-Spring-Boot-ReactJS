package com.hiennguyen.ims.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hiennguyen.ims.dtos.department.DepartmentBaseDTO;
import com.hiennguyen.ims.dtos.department.DepartmentCreateUpdateDTO;
import com.hiennguyen.ims.dtos.department.DepartmentMasterDTO;
import com.hiennguyen.ims.dtos.department.DepartmentSearchDTO;
import com.hiennguyen.ims.response.CustomResponseData;
import com.hiennguyen.ims.services.interfaces.IDepartmentService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/departments")
@Tag(name = "Departments", description = "APIs for managing departments")
public class DepartmentController {
    @Autowired
    private IDepartmentService departmentService;

    @Autowired
    private PagedResourcesAssembler<DepartmentMasterDTO> pagedResourcesAssembler;

    // Get all
    @GetMapping
    @Operation(summary = "Get all departments")
    @ApiResponse(responseCode = "200", description = "Return all departments")
    public ResponseEntity<List<DepartmentBaseDTO>> getAll() {
        var departments = departmentService.findAll();
        return ResponseEntity.ok(departments);
    }

    // Get by name
    @GetMapping("/searchByName")
    @Operation(summary = "Search departments by department number")
    @ApiResponse(responseCode = "200", description = "Return departments that match the department number")
    public ResponseEntity<List<DepartmentMasterDTO>> searchByName(
            @RequestParam(required = false) String keyword) {
        var departments = departmentService.findByName(keyword);
        return ResponseEntity.ok(departments);
    }

    // Get with pagination
    @GetMapping("/search")
    @Operation(summary = "Search departments with pagination")
    @ApiResponse(responseCode = "200", description = "Return departments that match the keyword with pagination")
    public ResponseEntity<CustomResponseData<EntityModel<DepartmentMasterDTO>>> search(@ModelAttribute DepartmentSearchDTO searchDTO) {
        Page<DepartmentMasterDTO> departments = departmentService.findPaginated(searchDTO);
        var pagedModel = pagedResourcesAssembler.toModel(departments);
        var response = new CustomResponseData<>(
            pagedModel.getContent(),
            pagedModel.getMetadata(), 
            pagedModel.getLinks()
        );
        return ResponseEntity.ok(response);
    }

    // Get by Id
    @GetMapping("/{id}")
    @Operation(summary = "Get department by id")
    @ApiResponse(responseCode = "200", description = "Return department that match the id")
    public ResponseEntity<DepartmentMasterDTO> getById(@PathVariable UUID id) {
        var department = departmentService.findById(id);
        return ResponseEntity.ok(department);
    }

    // Create
    @PostMapping()
    @Operation(summary = "Create new department")
    @ApiResponse(responseCode = "200", description = "Return created department")
    @ApiResponse(responseCode = "400", description = "Return error message if create failed")
    public ResponseEntity<?> create(
            @Valid @RequestBody DepartmentCreateUpdateDTO departmentDTO,
            BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(bindingResult.getAllErrors());
        }
        var newDepartment = departmentService.create(departmentDTO);
        return ResponseEntity.ok(newDepartment);
    }

    // Update
    @PutMapping("/{id}")
    @Operation(summary = "Update department by id")
    @ApiResponse(responseCode = "200", description = "Return updated department")
    @ApiResponse(responseCode = "400", description = "Return error message if update failed")
    public ResponseEntity<?> update(
            @PathVariable UUID id,
            @Valid @RequestBody DepartmentCreateUpdateDTO departmentDTO,
            BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(bindingResult.getAllErrors());
        }
        var updatedDepartment = departmentService.update(id, departmentDTO);
        return ResponseEntity.ok(updatedDepartment);
    }

    // Delete
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete department by id")
    @ApiResponse(responseCode = "200", description = "Return true if delete successfully")
    @ApiResponse(responseCode = "400", description = "Return error message if delete failed")
    public ResponseEntity<?> delete(@PathVariable UUID id) {
        var result = departmentService.delete(id);
        return ResponseEntity.ok(result);
    }
}
