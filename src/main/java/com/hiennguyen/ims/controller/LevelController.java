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

import com.hiennguyen.ims.dtos.level.LevelBaseDTO;
import com.hiennguyen.ims.dtos.level.LevelCreateUpdateDTO;
import com.hiennguyen.ims.dtos.level.LevelMasterDTO;
import com.hiennguyen.ims.dtos.level.LevelSearchDTO;
import com.hiennguyen.ims.response.CustomResponseData;
import com.hiennguyen.ims.services.interfaces.ILevelService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/levels")
@Tag(name = "Levels", description = "APIs for managing levels")
public class LevelController {
    @Autowired
    private ILevelService levelService;

    @Autowired
    private PagedResourcesAssembler<LevelMasterDTO> pagedResourcesAssembler;

    // Get all
    @GetMapping
    @Operation(summary = "Get all levels")
    @ApiResponse(responseCode = "200", description = "Return all levels")
    public ResponseEntity<List<LevelBaseDTO>> getAll() {
        var levels = levelService.findAll();
        return ResponseEntity.ok(levels);
    }

    // Get by name
    @GetMapping("/searchByName")
    @Operation(summary = "Search levels by level number")
    @ApiResponse(responseCode = "200", description = "Return levels that match the level number")
    public ResponseEntity<List<LevelMasterDTO>> searchByName(
            @RequestParam(required = false) String keyword) {
        var levels = levelService.findByName(keyword);
        return ResponseEntity.ok(levels);
    }

    // Get with pagination
    @GetMapping("/search")
    @Operation(summary = "Search levels with pagination")
    @ApiResponse(responseCode = "200", description = "Return levels that match the keyword with pagination")
    public ResponseEntity<CustomResponseData<EntityModel<LevelMasterDTO>>> search(@ModelAttribute LevelSearchDTO searchDTO) {
        Page<LevelMasterDTO> levels = levelService.findPaginated(searchDTO);
        var pagedModel = pagedResourcesAssembler.toModel(levels);
        var response = new CustomResponseData<>(
            pagedModel.getContent(),
            pagedModel.getMetadata(), 
            pagedModel.getLinks()
        );
        return ResponseEntity.ok(response);
    }

    // Get by Id
    @GetMapping("/{id}")
    @Operation(summary = "Get level by id")
    @ApiResponse(responseCode = "200", description = "Return level that match the id")
    public ResponseEntity<LevelMasterDTO> getById(@PathVariable UUID id) {
        var level = levelService.findById(id);
        return ResponseEntity.ok(level);
    }

    // Create
    @PostMapping()
    @Operation(summary = "Create new level")
    @ApiResponse(responseCode = "200", description = "Return created level")
    @ApiResponse(responseCode = "400", description = "Return error message if create failed")
    public ResponseEntity<?> create(
            @Valid @RequestBody LevelCreateUpdateDTO levelDTO,
            BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(bindingResult.getAllErrors());
        }
        var newLevel = levelService.create(levelDTO);
        return ResponseEntity.ok(newLevel);
    }

    // Update
    @PutMapping("/{id}")
    @Operation(summary = "Update level by id")
    @ApiResponse(responseCode = "200", description = "Return updated level")
    @ApiResponse(responseCode = "400", description = "Return error message if update failed")
    public ResponseEntity<?> update(
            @PathVariable UUID id,
            @Valid @RequestBody LevelCreateUpdateDTO levelDTO,
            BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(bindingResult.getAllErrors());
        }
        var updatedLevel = levelService.update(id, levelDTO);
        return ResponseEntity.ok(updatedLevel);
    }

    // Delete
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete level by id")
    @ApiResponse(responseCode = "200", description = "Return true if delete successfully")
    @ApiResponse(responseCode = "400", description = "Return error message if delete failed")
    public ResponseEntity<?> delete(@PathVariable UUID id) {
        var result = levelService.delete(id);
        return ResponseEntity.ok(result);
    }
}
