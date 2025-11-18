package com.hiennguyen.ims.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hiennguyen.ims.dtos.auth.ChangePasswordRequestDTO;
import com.hiennguyen.ims.dtos.auth.LoginRequestDTO;
import com.hiennguyen.ims.dtos.auth.LoginResponseDTO;
import com.hiennguyen.ims.dtos.auth.ResetPasswordRequestDTO;
import com.hiennguyen.ims.dtos.auth.ValidateResetPasswordTokenRequestDTO;
import com.hiennguyen.ims.dtos.user.UserInformationDTO;
import com.hiennguyen.ims.services.interfaces.IAuthService;
import com.hiennguyen.ims.services.interfaces.ITokenService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Auth", description = "Authentication APIs")
public class AuthController {
    @Autowired
    private IAuthService authService;

    @Autowired
    private AuthenticationManagerBuilder authenticationManagerBuilder;

    @Autowired
    private ITokenService tokenService;

    // Login API
    @PostMapping("/login")
    @Operation(summary = "Login with username and password", description = "Login API")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequestDTO loginRequestDTO, BindingResult bidiBindingResult) {
        // Validate request
        if (bidiBindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(bidiBindingResult.getAllErrors());
        }

        // Create authentication token username and password
        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(loginRequestDTO.getUsername(), loginRequestDTO.getPassword());

        // Authentication user
        Authentication authentication = authenticationManagerBuilder.getObject().authenticate(authenticationToken);

        // Set authentication to security context
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // Generate JWT token
        String accessToken = tokenService.generateToken(authentication);

        UserInformationDTO userInformationDTO = authService.getUserInformationDTO(loginRequestDTO.getUsername());

        // Create response
        LoginResponseDTO loginResponseDTO = new LoginResponseDTO();
        loginResponseDTO.setAccessToken(accessToken);
        loginResponseDTO.setUser(userInformationDTO);

        return ResponseEntity.ok(loginResponseDTO);
    }

    // Request reset password API
    @PostMapping("/request-reset-password")
    @Operation(summary = "Request reset password", description = "Request reset password API")
    public ResponseEntity<?> requestResetPassword(@Valid @RequestBody ResetPasswordRequestDTO resetPasswordRequestDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(bindingResult.getAllErrors());
        }

        var result = authService.requestResetPassword(resetPasswordRequestDTO);

        return ResponseEntity.ok().body(result);
    }

    // Validate reset password token API
    @PostMapping("/validate-reset-password-token")
    @Operation(summary = "Validate reset password token", description = "Validate reset password token API")
    public ResponseEntity<?> validateResetPasswordToken(@Valid @RequestBody ValidateResetPasswordTokenRequestDTO requestDTO, BindingResult bindingResult) {
        // Validate request
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(bindingResult.getAllErrors());
        }

        // Validate reset password token
        var result = authService.validateResetPasswordToken(requestDTO);
        return ResponseEntity.ok().body(result);
    }

    // Change password API
    @PostMapping("/change-password")
    @Operation(summary = "Change password", description = "Change password API")
    public ResponseEntity<?> changePassword(@Valid @RequestBody ChangePasswordRequestDTO requestDTO, BindingResult bindingResult){
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(bindingResult.getAllErrors());
        }

        //change password
        var result = authService.changePassword(requestDTO);
        return ResponseEntity.ok().body(result);
    }
}
