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

import com.hiennguyen.ims.dtos.position.PositionBaseDTO;
import com.hiennguyen.ims.dtos.position.PositionCreateUpdateDTO;
import com.hiennguyen.ims.dtos.position.PositionMasterDTO;
import com.hiennguyen.ims.dtos.position.PositionSearchDTO;
import com.hiennguyen.ims.response.CustomResponseData;
import com.hiennguyen.ims.services.interfaces.IPositionService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/positions")
@Tag(name = "Positions", description = "APIs for managing positions")
public class PositionController {
    @Autowired
    private IPositionService positionService;

    @Autowired
    private PagedResourcesAssembler<PositionMasterDTO> pagedResourcesAssembler;

    // Get all
    @GetMapping
    @Operation(summary = "Get all positions")
    @ApiResponse(responseCode = "200", description = "Return all positions")
    public ResponseEntity<List<PositionBaseDTO>> getAll() {
        var positions = positionService.findAll();
        return ResponseEntity.ok(positions);
    }

    // Get by name
    @GetMapping("/searchByName")
    @Operation(summary = "Search positions by position number")
    @ApiResponse(responseCode = "200", description = "Return positions that match the position number")
    public ResponseEntity<List<PositionMasterDTO>> searchByName(
            @RequestParam(required = false) String keyword) {
        var positions = positionService.findByName(keyword);
        return ResponseEntity.ok(positions);
    }

    // Get with pagination
    @GetMapping("/search")
    @Operation(summary = "Search positions with pagination")
    @ApiResponse(responseCode = "200", description = "Return positions that match the keyword with pagination")
    public ResponseEntity<CustomResponseData<EntityModel<PositionMasterDTO>>> search(@ModelAttribute PositionSearchDTO searchDTO) {
        Page<PositionMasterDTO> positions = positionService.findPaginated(searchDTO);
        var pagedModel = pagedResourcesAssembler.toModel(positions);
        var response = new CustomResponseData<>(
            pagedModel.getContent(),
            pagedModel.getMetadata(), 
            pagedModel.getLinks()
        );
        return ResponseEntity.ok(response);
    }

    // Get by Id
    @GetMapping("/{id}")
    @Operation(summary = "Get position by id")
    @ApiResponse(responseCode = "200", description = "Return position that match the id")
    public ResponseEntity<PositionMasterDTO> getById(@PathVariable UUID id) {
        var position = positionService.findById(id);
        return ResponseEntity.ok(position);
    }

    // Create
    @PostMapping()
    @Operation(summary = "Create new position")
    @ApiResponse(responseCode = "200", description = "Return created position")
    @ApiResponse(responseCode = "400", description = "Return error message if create failed")
    public ResponseEntity<?> create(
            @Valid @RequestBody PositionCreateUpdateDTO positionDTO,
            BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(bindingResult.getAllErrors());
        }
        var newPosition = positionService.create(positionDTO);
        return ResponseEntity.ok(newPosition);
    }

    // Update
    @PutMapping("/{id}")
    @Operation(summary = "Update position by id")
    @ApiResponse(responseCode = "200", description = "Return updated position")
    @ApiResponse(responseCode = "400", description = "Return error message if update failed")
    public ResponseEntity<?> update(
            @PathVariable UUID id,
            @Valid @RequestBody PositionCreateUpdateDTO positionDTO,
            BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(bindingResult.getAllErrors());
        }
        var updatedPosition = positionService.update(id, positionDTO);
        return ResponseEntity.ok(updatedPosition);
    }

    // Delete
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete position by id")
    @ApiResponse(responseCode = "200", description = "Return true if delete successfully")
    @ApiResponse(responseCode = "400", description = "Return error message if delete failed")
    public ResponseEntity<?> delete(@PathVariable UUID id) {
        var result = positionService.delete(id);
        return ResponseEntity.ok(result);
    }
}
