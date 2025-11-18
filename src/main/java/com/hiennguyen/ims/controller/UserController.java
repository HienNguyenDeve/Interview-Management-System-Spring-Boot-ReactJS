package com.hiennguyen.ims.controller;

import java.util.List;
import java.util.Map;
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

import com.hiennguyen.ims.dtos.user.ChangePasswordDTO;
import com.hiennguyen.ims.dtos.user.ProfileUpdateDTO;
import com.hiennguyen.ims.dtos.user.UserBaseDTO;
import com.hiennguyen.ims.dtos.user.UserCreateUpdateDTO;
import com.hiennguyen.ims.dtos.user.UserMasterDTO;
import com.hiennguyen.ims.dtos.user.UserSearchDTO;
import com.hiennguyen.ims.response.CustomResponseData;
import com.hiennguyen.ims.services.interfaces.IUserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Users", description = "APIs for managing users")
public class UserController {
    @Autowired
    private IUserService userService;

    @Autowired
    private PagedResourcesAssembler<UserMasterDTO> pagedResourcesAssembler;

    // Get all
    @GetMapping
    @Operation(summary = "Get all users")
    @ApiResponse(responseCode = "200", description = "Return all users")
    public ResponseEntity<List<UserBaseDTO>> getAll() {
        var userDTOs = userService.findAll();
        return ResponseEntity.ok(userDTOs);
    }

    // Get by keyword
    @GetMapping("/searchByKeyword")
    @Operation(summary = "Search users by user number")
    @ApiResponse(responseCode = "200", description = "Return users that match the user number")
    public ResponseEntity<List<UserMasterDTO>> searchByKeyword(@RequestParam(required = false) String keyword) {
        var userDTOs = userService.findByKeyword(keyword);
        return ResponseEntity.ok(userDTOs);
    }

    // Get with pagination
    @GetMapping("/search")
    @Operation(summary = "Search users with pagination")
    @ApiResponse(responseCode = "200", description = "Return users that match the keyword with pagination")
    public ResponseEntity<CustomResponseData<EntityModel<UserMasterDTO>>>
            search(@ModelAttribute UserSearchDTO searchDTO) {
        Page<UserMasterDTO> users = userService.search(searchDTO);
        // Convert to paged model
        var pagedModel = pagedResourcesAssembler.toModel(users);
        // Prepare response
        var response = new CustomResponseData<>(
                pagedModel.getContent(),
                pagedModel.getMetadata(),
                pagedModel.getLinks()
            );
        return ResponseEntity.ok(response);
    }

    // Get by id
    @GetMapping("/{id}")
    @Operation(summary = "Get user by id")
    @ApiResponse(responseCode = "200", description = "Return user that match the id")
    public ResponseEntity<UserMasterDTO> getById(@PathVariable String id) {
        var user = userService.findById(id);
        return ResponseEntity.ok(user);
    }

    // Create
    @PostMapping()
    @Operation(summary = "Create new user")
    @ApiResponse(responseCode = "200", description = "Return created user")
    @ApiResponse(responseCode = "400", description = "Return error message if create failed")
    public ResponseEntity<?> create(@Valid @RequestBody UserCreateUpdateDTO userDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(bindingResult.getAllErrors());
        }
        var newUser = userService.create(userDTO);
        if (newUser == null) {
            return ResponseEntity.badRequest().body("Failed to create user");
        }
        return ResponseEntity.ok(newUser);
    }

    // Update
    @PutMapping("/{id}")
    @Operation(summary = "Update user by id")
    @ApiResponse(responseCode = "200", description = "Return updated user")
    @ApiResponse(responseCode = "400", description = "Return error message if update failed")
    public ResponseEntity<?> update(
        @PathVariable UUID id, 
        @Valid @RequestBody UserCreateUpdateDTO userDTO, 
        BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(bindingResult.getAllErrors());
        }
        var updatedUser = userService.update(id, userDTO);
        if (updatedUser == null) {
            return ResponseEntity.badRequest().body("Failed to update user");
        }
        return ResponseEntity.ok(updatedUser);
    }

    // Delete
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete user by id")
    @ApiResponse(responseCode = "200", description = "Return true if delete successfully")
    @ApiResponse(responseCode = "400", description = "Return error message if delete failed")
    public ResponseEntity<?> delete(@PathVariable UUID id) {
        var result = userService.delete(id);
        return ResponseEntity.ok(result);
    }

    // Update profile
    @PutMapping("/update-profile")
    @Operation(summary = "Update user profile")
    @ApiResponse(responseCode = "200", description = "Return updated user")
    @ApiResponse(responseCode = "400", description = "Return error message if update failed")
    public ResponseEntity<?> updateProfile(@Valid @RequestBody ProfileUpdateDTO request, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(bindingResult.getAllErrors());
        }
        var result = userService.updateProfile(request);
        return ResponseEntity.ok(result);
    }

    // Change password
    @PutMapping("/change-password")
    @Operation(summary = "Change user password")
    @ApiResponse(responseCode = "200", description = "Return true if change password successfully")
    @ApiResponse(responseCode = "400", description = "Return error message if change password failed")
    public ResponseEntity<?> changePassword(@Valid @RequestBody ChangePasswordDTO request, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(bindingResult.getAllErrors());
        }
        var result = userService.changePassword(request);
        return ResponseEntity.ok(result);
    }

    // Change active
    @PutMapping("/{id}/active")
    @Operation(summary = "Active or deactivate a user")
    @ApiResponse(responseCode = "200", description = "Return true if operation is successfull")
    @ApiResponse(responseCode = "400", description = "Return error message if operation failed")
    public ResponseEntity<?> toggleActiveStatus(@PathVariable UUID id, @RequestBody Map<String, Boolean> status) {
        if (!status.containsKey("isActive")) {
            return ResponseEntity.badRequest().body("Missing 'isActive' filed");
        }
        boolean isActive = status.get("isActive");
        boolean result = userService.toggleActiveStatus(id, isActive);
        return ResponseEntity.ok(result);
    }
}
