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

import com.hiennguyen.ims.dtos.candidate.CandidateBaseDTO;
import com.hiennguyen.ims.dtos.candidate.CandidateCreateUpdateDTO;
import com.hiennguyen.ims.dtos.candidate.CandidateMasterDTO;
import com.hiennguyen.ims.dtos.candidate.CandidateSearchDTO;
import com.hiennguyen.ims.response.CustomResponseData;
import com.hiennguyen.ims.services.interfaces.ICandidateService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/candidates")
@Tag(name = "Candidates", description = "APIs for managing candidates")
public class CandidateController {
    @Autowired
    private ICandidateService candidateService;

    @Autowired
    private PagedResourcesAssembler<CandidateMasterDTO> pagedResourcesAssembler;

    // Get all
    @GetMapping
    @Operation(summary = "Get all candidates")
    @ApiResponse(responseCode = "200", description = "Return all candidates")
    public ResponseEntity<List<CandidateBaseDTO>> getAll() {
        var candidates = candidateService.findAll();
        return ResponseEntity.ok(candidates);
    }

    // Get by name
    @GetMapping("/searchByName")
    @Operation(summary = "Search candidates by candidate number")
    @ApiResponse(responseCode = "200", description = "Return candidates that match the candidate number")
    public ResponseEntity<List<CandidateMasterDTO>> searchByName(
            @RequestParam(required = false) String keyword) {
        var candidates = candidateService.findByName(keyword);
        return ResponseEntity.ok(candidates);
    }

    // Get with pagination
    @GetMapping("/search")
    @Operation(summary = "Search candidates with pagination")
    @ApiResponse(responseCode = "200", description = "Return candidates that match the keyword with pagination")
    public ResponseEntity<CustomResponseData<EntityModel<CandidateMasterDTO>>> search(@ModelAttribute CandidateSearchDTO searchDTO) {
        Page<CandidateMasterDTO> candidates = candidateService.findPaginated(searchDTO);
        var pagedModel = pagedResourcesAssembler.toModel(candidates);
        var response = new CustomResponseData<>(
            pagedModel.getContent(),
            pagedModel.getMetadata(), 
            pagedModel.getLinks()
        );
        return ResponseEntity.ok(response);
    }

    // Get by Id
    @GetMapping("/{id}")
    @Operation(summary = "Get candidate by id")
    @ApiResponse(responseCode = "200", description = "Return candidate that match the id")
    public ResponseEntity<CandidateMasterDTO> getById(@PathVariable UUID id) {
        var candidate = candidateService.findById(id);
        return ResponseEntity.ok(candidate);
    }

    // Create
    @PostMapping()
    @Operation(summary = "Create new candidate")
    @ApiResponse(responseCode = "200", description = "Return created candidate")
    @ApiResponse(responseCode = "400", description = "Return error message if create failed")
    public ResponseEntity<?> create(
            @Valid @RequestBody CandidateCreateUpdateDTO candidateDTO,
            BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(bindingResult.getAllErrors());
        }
        var newCandidate = candidateService.create(candidateDTO);
        return ResponseEntity.ok(newCandidate);
    }

    // Update
    @PutMapping("/{id}")
    @Operation(summary = "Update candidate by id")
    @ApiResponse(responseCode = "200", description = "Return updated candidate")
    @ApiResponse(responseCode = "400", description = "Return error message if update failed")
    public ResponseEntity<?> update(
            @PathVariable UUID id,
            @Valid @RequestBody CandidateCreateUpdateDTO candidateDTO,
            BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(bindingResult.getAllErrors());
        }
        var updatedCandidate = candidateService.update(id, candidateDTO);
        return ResponseEntity.ok(updatedCandidate);
    }

    // Delete
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete candidate by id")
    @ApiResponse(responseCode = "200", description = "Return true if delete successfully")
    @ApiResponse(responseCode = "400", description = "Return error message if delete failed")
    public ResponseEntity<?> delete(@PathVariable UUID id) {
        var result = candidateService.delete(id);
        return ResponseEntity.ok(result);
    }
}
