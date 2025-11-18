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

import com.hiennguyen.ims.dtos.skill.SkillBaseDTO;
import com.hiennguyen.ims.dtos.skill.SkillCreateUpdateDTO;
import com.hiennguyen.ims.dtos.skill.SkillMasterDTO;
import com.hiennguyen.ims.dtos.skill.SkillSearchDTO;
import com.hiennguyen.ims.response.CustomResponseData;
import com.hiennguyen.ims.services.interfaces.ISkillService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/skills")
@Tag(name = "Skills", description = "APIs for managing skills")
public class SkillController {
    @Autowired
    private ISkillService skillService;

    @Autowired
    private PagedResourcesAssembler<SkillMasterDTO> pagedResourcesAssembler;

    // Get all
    @GetMapping
    @Operation(summary = "Get all skills")
    @ApiResponse(responseCode = "200", description = "Return all skills")
    public ResponseEntity<List<SkillBaseDTO>> getAll() {
        var skills = skillService.findAll();
        return ResponseEntity.ok(skills);
    }

    // Get by name
    @GetMapping("/searchByName")
    @Operation(summary = "Search skills by skill number")
    @ApiResponse(responseCode = "200", description = "Return skills that match the skill number")
    public ResponseEntity<List<SkillMasterDTO>> searchByName(
            @RequestParam(required = false) String keyword) {
        var skills = skillService.findByName(keyword);
        return ResponseEntity.ok(skills);
    }

    // Get with pagination
    @GetMapping("/search")
    @Operation(summary = "Search skills with pagination")
    @ApiResponse(responseCode = "200", description = "Return skills that match the keyword with pagination")
    public ResponseEntity<CustomResponseData<EntityModel<SkillMasterDTO>>> search(@ModelAttribute SkillSearchDTO searchDTO) {
        Page<SkillMasterDTO> skills = skillService.findPaginated(searchDTO);
        var pagedModel = pagedResourcesAssembler.toModel(skills);
        var response = new CustomResponseData<>(
            pagedModel.getContent(),
            pagedModel.getMetadata(), 
            pagedModel.getLinks()
        );
        return ResponseEntity.ok(response);
    }

    // Get by Id
    @GetMapping("/{id}")
    @Operation(summary = "Get skill by id")
    @ApiResponse(responseCode = "200", description = "Return skill that match the id")
    public ResponseEntity<SkillMasterDTO> getById(@PathVariable UUID id) {
        var skill = skillService.findById(id);
        return ResponseEntity.ok(skill);
    }

    // Create
    @PostMapping()
    @Operation(summary = "Create new skill")
    @ApiResponse(responseCode = "200", description = "Return created skill")
    @ApiResponse(responseCode = "400", description = "Return error message if create failed")
    public ResponseEntity<?> create(
            @Valid @RequestBody SkillCreateUpdateDTO skillDTO,
            BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(bindingResult.getAllErrors());
        }
        var newSkill = skillService.create(skillDTO);
        return ResponseEntity.ok(newSkill);
    }

    // Update
    @PutMapping("/{id}")
    @Operation(summary = "Update skill by id")
    @ApiResponse(responseCode = "200", description = "Return updated skill")
    @ApiResponse(responseCode = "400", description = "Return error message if update failed")
    public ResponseEntity<?> update(
            @PathVariable UUID id,
            @Valid @RequestBody SkillCreateUpdateDTO skillDTO,
            BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(bindingResult.getAllErrors());
        }
        var updatedSkill = skillService.update(id, skillDTO);
        return ResponseEntity.ok(updatedSkill);
    }

    // Delete
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete skill by id")
    @ApiResponse(responseCode = "200", description = "Return true if delete successfully")
    @ApiResponse(responseCode = "400", description = "Return error message if delete failed")
    public ResponseEntity<?> delete(@PathVariable UUID id) {
        var result = skillService.delete(id);
        return ResponseEntity.ok(result);
    }
}
