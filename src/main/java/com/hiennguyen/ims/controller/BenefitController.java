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

import com.hiennguyen.ims.dtos.benefit.BenefitBaseDTO;
import com.hiennguyen.ims.dtos.benefit.BenefitCreateUpdateDTO;
import com.hiennguyen.ims.dtos.benefit.BenefitMasterDTO;
import com.hiennguyen.ims.dtos.benefit.BenefitSearchDTO;
import com.hiennguyen.ims.response.CustomResponseData;
import com.hiennguyen.ims.services.interfaces.IBenefitService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/benefits")
@Tag(name = "Benefits", description = "APIs for managing benefits")
public class BenefitController {
    @Autowired
    private IBenefitService benefitService;

    @Autowired
    private PagedResourcesAssembler<BenefitMasterDTO> pagedResourcesAssembler;

    // Get all
    @GetMapping
    @Operation(summary = "Get all benefits")
    @ApiResponse(responseCode = "200", description = "Return all benefits")
    public ResponseEntity<List<BenefitBaseDTO>> getAll() {
        var benefits = benefitService.findAll();
        return ResponseEntity.ok(benefits);
    }

    // Get by name
    @GetMapping("/searchByName")
    @Operation(summary = "Search benefits by benefit number")
    @ApiResponse(responseCode = "200", description = "Return benefits that match the benefit number")
    public ResponseEntity<List<BenefitMasterDTO>> searchByName(
            @RequestParam(required = false) String keyword) {
        var benefits = benefitService.findByName(keyword);
        return ResponseEntity.ok(benefits);
    }

    // Get with pagination
    @GetMapping("/search")
    @Operation(summary = "Search benefits with pagination")
    @ApiResponse(responseCode = "200", description = "Return benefits that match the keyword with pagination")
    public ResponseEntity<CustomResponseData<EntityModel<BenefitMasterDTO>>> search(@ModelAttribute BenefitSearchDTO searchDTO) {
        Page<BenefitMasterDTO> benefits = benefitService.findPaginated(searchDTO);
        var pagedModel = pagedResourcesAssembler.toModel(benefits);
        var response = new CustomResponseData<>(
            pagedModel.getContent(),
            pagedModel.getMetadata(), 
            pagedModel.getLinks()
        );
        return ResponseEntity.ok(response);
    }

    // Get by Id
    @GetMapping("/{id}")
    @Operation(summary = "Get benefit by id")
    @ApiResponse(responseCode = "200", description = "Return benefit that match the id")
    public ResponseEntity<BenefitMasterDTO> getById(@PathVariable UUID id) {
        var benefit = benefitService.findById(id);
        return ResponseEntity.ok(benefit);
    }

    // Create
    @PostMapping()
    @Operation(summary = "Create new benefit")
    @ApiResponse(responseCode = "200", description = "Return created benefit")
    @ApiResponse(responseCode = "400", description = "Return error message if create failed")
    public ResponseEntity<?> create(
            @Valid @RequestBody BenefitCreateUpdateDTO benefitDTO,
            BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(bindingResult.getAllErrors());
        }
        var newBenefit = benefitService.create(benefitDTO);
        return ResponseEntity.ok(newBenefit);
    }

    // Update
    @PutMapping("/{id}")
    @Operation(summary = "Update benefit by id")
    @ApiResponse(responseCode = "200", description = "Return updated benefit")
    @ApiResponse(responseCode = "400", description = "Return error message if update failed")
    public ResponseEntity<?> update(
            @PathVariable UUID id,
            @Valid @RequestBody BenefitCreateUpdateDTO benefitDTO,
            BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(bindingResult.getAllErrors());
        }
        var updatedBenefit = benefitService.update(id, benefitDTO);
        return ResponseEntity.ok(updatedBenefit);
    }

    // Delete
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete benefit by id")
    @ApiResponse(responseCode = "200", description = "Return true if delete successfully")
    @ApiResponse(responseCode = "400", description = "Return error message if delete failed")
    public ResponseEntity<?> delete(@PathVariable UUID id) {
        var result = benefitService.delete(id);
        return ResponseEntity.ok(result);
    }
}
