package com.hiennguyen.ims.services.implementations;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hiennguyen.ims.dtos.auth.ChangePasswordRequestDTO;
import com.hiennguyen.ims.dtos.auth.ResetPasswordRequestDTO;
import com.hiennguyen.ims.dtos.auth.ValidateResetPasswordTokenRequestDTO;
import com.hiennguyen.ims.dtos.email.EmailRequestDTO;
import com.hiennguyen.ims.dtos.user.UserInformationDTO;
import com.hiennguyen.ims.entities.User;
import com.hiennguyen.ims.mapper.IUserMapper;
import com.hiennguyen.ims.repository.IUserRepository;
import com.hiennguyen.ims.services.interfaces.IAuthService;
import com.hiennguyen.ims.services.interfaces.IEmailService;
import com.hiennguyen.ims.services.interfaces.IPasswordService;

@Service
@Transactional
public class AuthService implements IAuthService, UserDetailsService{

    @Autowired
    private IUserRepository userRepository;

    @Autowired
    private IUserMapper userMapper;

    @Autowired
    private IPasswordService passwordService;

    @Autowired
    private IEmailService emailService;

    @Value("${ims.email.template.reset-password.name}")
    private String resetPasswordEmailTemplateName;

    @Value("${ims.frontend.url}")
    private String frontendUrl;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Find user by username and password
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        Set<GrantedAuthority> authorities = user.getRoles().stream()
            .map(role -> "ROLE_" + role.getName())
            .map(SimpleGrantedAuthority::new )
            .collect(Collectors.toSet());

        return new org.springframework.security.core.userdetails.User(user.getUsername(), user.getPassword(), authorities);
    }

    @Override
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    @Override
    public UserInformationDTO getUserInformationDTO(String username) {
        var currentUser = userRepository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return userMapper.toInformationDTO(currentUser);
    }

    @Override
    public boolean requestResetPassword(ResetPasswordRequestDTO request) {
        var user = userRepository.findByEmail(request.getEmail());
        if (user == null) {
            throw new UsernameNotFoundException("User not found");
        }

        String token = passwordService.generatePasswordResetToken(request.getEmail());

        // Send Email with token to user
        EmailRequestDTO emailRequest = new EmailRequestDTO();
        emailRequest.setTo(request.getEmail());
        emailRequest.setSubject("Reset password");
        emailRequest.setTemplateName(resetPasswordEmailTemplateName);

        Map<String, Object> model = Map.of(
            "email", user.getEmail(),
            "resetLink", frontendUrl + "/reset-password?token=" + token
        );
        emailRequest.setVariables(model);
        emailService.sendEmailAsync(emailRequest);

        return true;
    }

    @Override
    public boolean validateResetPasswordToken(ValidateResetPasswordTokenRequestDTO request) {
        return passwordService.validatePasswordResetToken(request.getToken());
    }

    @Override
    public boolean changePassword(ChangePasswordRequestDTO request) {
        String email = passwordService.getEmailFromPasswordResetToken(request.getToken());
        User user = userRepository.findByEmail(email);
        if (user == null) {
            throw new UsernameNotFoundException("User not found");
        }

        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("New password and confirm password are not matched");
        }

        // Change password
        user.setPassword(passwordService.hashPassword(request.getNewPassword()));
        userRepository.save(user);

        // Delete password reset token
        var result = passwordService.deletePasswordResetToken(request.getToken());

        return result;
    }
    
}
