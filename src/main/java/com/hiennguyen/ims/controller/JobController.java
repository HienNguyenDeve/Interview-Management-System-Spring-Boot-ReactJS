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

import com.hiennguyen.ims.dtos.job.JobBaseDTO;
import com.hiennguyen.ims.dtos.job.JobCreateUpdateDTO;
import com.hiennguyen.ims.dtos.job.JobMasterDTO;
import com.hiennguyen.ims.dtos.job.JobSearchDTO;
import com.hiennguyen.ims.response.CustomResponseData;
import com.hiennguyen.ims.services.interfaces.IJobService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/jobs")
@Tag(name = "Jobs", description = "APIs for managing jobs")
public class JobController {
    @Autowired
    private IJobService jobService;

    @Autowired
    private PagedResourcesAssembler<JobMasterDTO> pagedResourcesAssembler;

    // Get all
    @GetMapping
    @Operation(summary = "Get all jobs")
    @ApiResponse(responseCode = "200", description = "Return all jobs")
    public ResponseEntity<List<JobBaseDTO>> getAll() {
        var jobs = jobService.findAll();
        return ResponseEntity.ok(jobs);
    }

    // Get by name
    @GetMapping("/searchByName")
    @Operation(summary = "Search jobs by job number")
    @ApiResponse(responseCode = "200", description = "Return jobs that match the job number")
    public ResponseEntity<List<JobMasterDTO>> searchByName(
            @RequestParam(required = false) String keyword) {
        var jobs = jobService.findByName(keyword);
        return ResponseEntity.ok(jobs);
    }

    // Get with pagination
    @GetMapping("/search")
    @Operation(summary = "Search jobs with pagination")
    @ApiResponse(responseCode = "200", description = "Return jobs that match the keyword with pagination")
    public ResponseEntity<CustomResponseData<EntityModel<JobMasterDTO>>> search(@ModelAttribute JobSearchDTO searchDTO) {
        Page<JobMasterDTO> jobs = jobService.findPaginated(searchDTO);
        var pagedModel = pagedResourcesAssembler.toModel(jobs);
        var response = new CustomResponseData<>(
            pagedModel.getContent(),
            pagedModel.getMetadata(), 
            pagedModel.getLinks()
        );
        return ResponseEntity.ok(response);
    }

    // Get by Id
    @GetMapping("/{id}")
    @Operation(summary = "Get job by id")
    @ApiResponse(responseCode = "200", description = "Return job that match the id")
    public ResponseEntity<JobMasterDTO> getById(@PathVariable UUID id) {
        var job = jobService.findById(id);
        return ResponseEntity.ok(job);
    }

    // Create
    @PostMapping()
    @Operation(summary = "Create new job")
    @ApiResponse(responseCode = "200", description = "Return created job")
    @ApiResponse(responseCode = "400", description = "Return error message if create failed")
    public ResponseEntity<?> create(
            @Valid @RequestBody JobCreateUpdateDTO jobDTO,
            BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(bindingResult.getAllErrors());
        }
        var newJob = jobService.create(jobDTO);
        return ResponseEntity.ok(newJob);
    }

    // Update
    @PutMapping("/{id}")
    @Operation(summary = "Update job by id")
    @ApiResponse(responseCode = "200", description = "Return updated job")
    @ApiResponse(responseCode = "400", description = "Return error message if update failed")
    public ResponseEntity<?> update(
            @PathVariable UUID id,
            @Valid @RequestBody JobCreateUpdateDTO jobDTO,
            BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(bindingResult.getAllErrors());
        }
        var updatedJob = jobService.update(id, jobDTO);
        return ResponseEntity.ok(updatedJob);
    }

    // Delete
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete job by id")
    @ApiResponse(responseCode = "200", description = "Return true if delete successfully")
    @ApiResponse(responseCode = "400", description = "Return error message if delete failed")
    public ResponseEntity<?> delete(@PathVariable UUID id) {
        var result = jobService.delete(id);
        return ResponseEntity.ok(result);
    }
}
