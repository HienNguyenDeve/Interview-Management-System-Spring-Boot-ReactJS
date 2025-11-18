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

import com.hiennguyen.ims.dtos.interview.InterviewBaseDTO;
import com.hiennguyen.ims.dtos.interview.InterviewCreateUpdateDTO;
import com.hiennguyen.ims.dtos.interview.InterviewMasterDTO;
import com.hiennguyen.ims.dtos.interview.InterviewSearchDTO;
import com.hiennguyen.ims.response.CustomResponseData;
import com.hiennguyen.ims.services.interfaces.IInterviewService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/interviews")
@Tag(name = "Interviews", description = "APIs for managing interviews")
public class InterviewController {
    @Autowired
    private IInterviewService interviewService;

    @Autowired
    private PagedResourcesAssembler<InterviewMasterDTO> pagedResourcesAssembler;

    // Get all
    @GetMapping
    @Operation(summary = "Get all interviews")
    @ApiResponse(responseCode = "200", description = "Return all interviews")
    public ResponseEntity<List<InterviewBaseDTO>> getAll() {
        var interviews = interviewService.findAll();
        return ResponseEntity.ok(interviews);
    }

    // Get by name
    @GetMapping("/searchByName")
    @Operation(summary = "Search interviews by interview number")
    @ApiResponse(responseCode = "200", description = "Return interviews that match the interview number")
    public ResponseEntity<List<InterviewMasterDTO>> searchByName(
            @RequestParam(required = false) String keyword) {
        var interviews = interviewService.findByName(keyword);
        return ResponseEntity.ok(interviews);
    }

    // Get with pagination
    @GetMapping("/search")
    @Operation(summary = "Search interviews with pagination")
    @ApiResponse(responseCode = "200", description = "Return interviews that match the keyword with pagination")
    public ResponseEntity<CustomResponseData<EntityModel<InterviewMasterDTO>>> search(@ModelAttribute InterviewSearchDTO searchDTO) {
        Page<InterviewMasterDTO> interviews = interviewService.findPaginated(searchDTO);
        var pagedModel = pagedResourcesAssembler.toModel(interviews);
        var response = new CustomResponseData<>(
            pagedModel.getContent(),
            pagedModel.getMetadata(), 
            pagedModel.getLinks()
        );
        return ResponseEntity.ok(response);
    }

    // Get by Id
    @GetMapping("/{id}")
    @Operation(summary = "Get interview by id")
    @ApiResponse(responseCode = "200", description = "Return interview that match the id")
    public ResponseEntity<InterviewMasterDTO> getById(@PathVariable UUID id) {
        var interview = interviewService.findById(id);
        return ResponseEntity.ok(interview);
    }

    // Create
    @PostMapping()
    @Operation(summary = "Create new interview")
    @ApiResponse(responseCode = "200", description = "Return created interview")
    @ApiResponse(responseCode = "400", description = "Return error message if create failed")
    public ResponseEntity<?> create(
            @Valid @RequestBody InterviewCreateUpdateDTO interviewDTO,
            BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(bindingResult.getAllErrors());
        }
        var newInterview = interviewService.create(interviewDTO);
        return ResponseEntity.ok(newInterview);
    }

    // Update
    @PutMapping("/{id}")
    @Operation(summary = "Update interview by id")
    @ApiResponse(responseCode = "200", description = "Return updated interview")
    @ApiResponse(responseCode = "400", description = "Return error message if update failed")
    public ResponseEntity<?> update(
            @PathVariable UUID id,
            @Valid @RequestBody InterviewCreateUpdateDTO interviewDTO,
            BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(bindingResult.getAllErrors());
        }
        var updatedInterview = interviewService.update(id, interviewDTO);
        return ResponseEntity.ok(updatedInterview);
    }

    // Delete
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete interview by id")
    @ApiResponse(responseCode = "200", description = "Return true if delete successfully")
    @ApiResponse(responseCode = "400", description = "Return error message if delete failed")
    public ResponseEntity<?> delete(@PathVariable UUID id) {
        var result = interviewService.delete(id);
        return ResponseEntity.ok(result);
    }
}
