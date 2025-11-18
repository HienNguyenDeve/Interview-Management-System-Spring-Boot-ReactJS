package com.hiennguyen.ims.services.implementations;

import java.time.ZoneId;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hiennguyen.ims.dtos.email.EmailRequestDTO;
import com.hiennguyen.ims.dtos.user.ChangePasswordDTO;
import com.hiennguyen.ims.dtos.user.ProfileUpdateDTO;
import com.hiennguyen.ims.dtos.user.UserBaseDTO;
import com.hiennguyen.ims.dtos.user.UserCreateUpdateDTO;
import com.hiennguyen.ims.dtos.user.UserInformationDTO;
import com.hiennguyen.ims.dtos.user.UserMasterDTO;
import com.hiennguyen.ims.dtos.user.UserSearchDTO;
import com.hiennguyen.ims.entities.Role;
import com.hiennguyen.ims.entities.User;
import com.hiennguyen.ims.mapper.IUserMapper;
import com.hiennguyen.ims.repository.IDepartmentRepository;
import com.hiennguyen.ims.repository.IRoleRepository;
import com.hiennguyen.ims.repository.IUserRepository;
import com.hiennguyen.ims.services.interfaces.IEmailService;
import com.hiennguyen.ims.services.interfaces.IPasswordService;
import com.hiennguyen.ims.services.interfaces.IUserService;
import com.hiennguyen.ims.utils.UserHelpers;

@Service
@Transactional
public class UserService implements IUserService{
    @Autowired
    private IUserRepository userRepository;

    @Autowired
    private IDepartmentRepository departmentRepository;

    @Autowired
    private IRoleRepository roleRepository;

    @Autowired
    private IUserMapper userMapper;

    @Autowired
    private IPasswordService passwordService;

    @Autowired
    private IEmailService emailService;

    @Value("${ims.common.password.length}")
    private int passwordLength;

    @Value("${ims.email.template.account-information.name}")
    private String accountInformationTemplate;

    @Override
    public List<UserBaseDTO> findAll() {
        var users = userRepository.findAll();
        return users.stream().map(userMapper::toBaseDTO).toList();
    }

    @Override
    public List<UserMasterDTO> findByKeyword(String keyword) {
        // Build specification dynamically
        Specification<User> spec = buildKeywordSpecification(keyword);

        // Fetch users suing the specification\
        List<User> users = userRepository.findAll(spec);

        // Map entities to DTOs
        return users.stream().map(userMapper::toMasterDTO).toList();
    }

    private Specification<User> buildKeywordSpecification(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return Specification.where(null);
        }

        return (root, query, cb) -> cb.or(
            cb.like(cb.lower(root.get("username")), "%" + keyword.toLowerCase() + "%"),
            cb.like(cb.lower(root.get("email")), "%" + keyword.toLowerCase() + "%"),
            cb.like(cb.lower(root.get("phoneNumber")), "%" + keyword.toLowerCase() + "%")
        );
    }

    @Override
    public Page<UserMasterDTO> search(UserSearchDTO searchDTO) {
        Specification<User> spec = buildKeywordSpecification(searchDTO.getKeyword());

        if (spec == null) {
            spec = Specification.where(null);
        }

        // Filter by position ID
        if (searchDTO.getDepartmentId() != null) {
            spec = spec.and((root, query, cb) -> cb
               .equal(root.get("department")
               .get("id"), searchDTO.getDepartmentId()));
        }

        // Filter by rol IDs
        if (searchDTO.getRoleIds() != null && !searchDTO.getRoleIds().isEmpty()) {
            spec = spec.and((root, query, cb) -> root
                .join("roles").get("id")
                .in(searchDTO.getRoleIds()));
        }

        // Filter by active
        if (searchDTO.getActive() != null) {
            spec = spec.and((root, query, cb) -> cb
                .equal(root.get("isActive"), searchDTO.getActive()));
        }

        // Filter by gender
        if (searchDTO.getGender() != null) {
            spec = spec.and((root, query, cb) -> cb
                .equal(root.get("gender"), searchDTO.getGender()));
        }

        var entities = userRepository.findAll(spec, searchDTO.toPageable());

        // Convert entities to DTOs
        return entities.map(userMapper::toMasterDTO);
    }

    @Override
    public UserMasterDTO findById(String id) {
        var user = userRepository.findById(UUID.fromString(id))
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return userMapper.toMasterDTO(user);
    }

    @Override
    public UserMasterDTO create(UserCreateUpdateDTO userDTO) {
        if (userDTO == null) {
            throw new IllegalArgumentException("User is null");
        }
        var existingUser = userRepository.findByEmailOrPhoneNumber(userDTO.getEmail(), userDTO.getPhoneNumber());
        if (existingUser != null) {
            if (existingUser.getEmail().equals(userDTO.getEmail())) {
                throw new IllegalArgumentException("User with email already exists");
            } else {
                throw new IllegalArgumentException("uset with phone number already exists");
            }
        }

        // Check department exists
        var department = departmentRepository.findById(userDTO.getDepartmentId())
            .orElseThrow(() -> new IllegalArgumentException("Department not found"));

        // Check roles exist
        var roles = roleRepository.findAllById(userDTO.getRoleIds());
        if (roles.size() != userDTO.getRoleIds().size()) {
            throw new IllegalArgumentException("Role not found");
        }

        var user = userMapper.toEntity(userDTO);

        String password = passwordService.generatePassword(passwordLength);
        user.setPassword(passwordService.hashPassword(password));

        String baseUsername = UserHelpers.generateUsername(userDTO.getFullName());

        // Tìm số lớn nhất hiện tại
        Integer maxNumber = userRepository.findMaxNumberForUsername(baseUsername);
        if (maxNumber != null) {
            maxNumber++;
            user.setUsername(baseUsername + maxNumber);
        } else {
            user.setUsername(baseUsername);
        }

        user.setDepartment(department);
        user.setRoles(Set.copyOf(roles));
        user = userRepository.save(user);

        // Check if user was saved
        boolean result = userRepository.existsByEmail(user.getEmail());

        if (!result) {
            throw new RuntimeException("Fail to create user");
        }

        // Send email with password to user
        EmailRequestDTO emailRequest = new EmailRequestDTO();
        emailRequest.setTo(user.getEmail());
        emailRequest.setSubject("Welcome to IMS");
        emailRequest.setTemplateName(accountInformationTemplate);
        Map<String, Object> model = Map.of(
            "username", user.getUsername(),
            "password", password
        );
        emailRequest.setVariables(model);
        emailService.sendEmailAsync(emailRequest);

        // Return
        return userMapper.toMasterDTO(user);
    }

    @Override
    public UserMasterDTO update(UUID id, UserCreateUpdateDTO userDTO) {
        if (userDTO == null) {
            throw new IllegalArgumentException("User is null");
        }

        var existingUser = userRepository.findByEmailOrPhoneNumber(userDTO.getEmail(), userDTO.getPhoneNumber());

        if (existingUser != null && !existingUser.getId().equals(id)) {
            if (existingUser.getEmail().equals(userDTO.getEmail())) {
                throw new IllegalArgumentException("User with email already exists");
            } else {
                throw new IllegalArgumentException("User with phone number already exists");
            }
        }

        var user = userRepository.findById(id)
             .orElseThrow(() -> new IllegalArgumentException("User not found"));

        // Check department exists
        var department = departmentRepository.findById(userDTO.getDepartmentId())
               .orElseThrow(() -> new IllegalArgumentException("Department not found"));

        // Check roles exist
        var roles = roleRepository.findAllById(userDTO.getRoleIds());

        // Check if all roles exist
        if (roles.size() != userDTO.getRoleIds().size()) {
            throw new IllegalArgumentException("Role not found");
        }

        // Create a mutable copy of the roles
        Set<Role> mutableRoles = new HashSet<>(user.getRoles());

        // Remove roles that are not in the new list
        mutableRoles.removeIf(role -> !roles.contains(role));

        if (!userDTO.getFullName().equals(existingUser.getFullName())) {
            // Update username
            String baseUsername = UserHelpers.generateUsername(userDTO.getFullName());
            Integer maxNumber = userRepository.findMaxNumberForUsernameAndId(baseUsername, id);

            if (maxNumber != null) {
                maxNumber++;
                user.setUsername(baseUsername + maxNumber);
            } else {
                user.setUsername(baseUsername);
            }
        }
        // Update entity properties
        userMapper.updateEntity(userDTO, user);
        user.setDepartment(department);
        // Add new roles
        mutableRoles.addAll(roles);
        user.setRoles(mutableRoles);
        user.setId(id);
        user = userRepository.save(user);

        // Send email
        EmailRequestDTO emailRequestDTO = new EmailRequestDTO();
        emailRequestDTO.setTo(userDTO.getEmail());
        emailRequestDTO.setSubject("Welcome to IMS again!");
        emailRequestDTO.setTemplateName(accountInformationTemplate);
        Map<String, Object> model = Map.of(
            "username", user.getUsername()
        );
        emailRequestDTO.setVariables(model);
        emailService.sendEmailAsync(emailRequestDTO);

        // Return
        return userMapper.toMasterDTO(user);
    }

    @Override
    public boolean delete(UUID id) {
        var user = userRepository.findById(id)
              .orElseThrow(() -> new IllegalArgumentException("User not found"));
        userRepository.delete(user);
        return !userRepository.existsById(id);
    }

    @Override
    public UserInformationDTO updateProfile(ProfileUpdateDTO request) {
        // Retrive current user ID from security context
        UserDetails currentUser = UserHelpers.getCurrentUser();
        if (currentUser == null) {
            throw new IllegalStateException("User is not authenticated");
        }

        // Fetch the user entity
        User existingUser = userRepository.findByUsername(currentUser.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        // Update user fields
        existingUser.setEmail(request.getEmail());
        existingUser.setPhoneNumber(request.getPhoneNumber());
        existingUser.setDateOfBirth(request.getDateOfBirth().toInstant().atZone(ZoneId.systemDefault()).toLocalDate());
        existingUser.setAddress(request.getAddress());
        existingUser.setGender(request.getGender());

        if (!request.getFullName().equals(existingUser.getFullName())) {
            existingUser.setFullName(request.getFullName());

            // Update username
            String baseUsername = UserHelpers.generateUsername(request.getFullName());
            Integer maxNumber = userRepository.findMaxNumberForUsernameAndId(baseUsername, existingUser.getId());
            if (maxNumber != null) {
                maxNumber++;
                existingUser.setUsername(baseUsername + maxNumber);
            } else {
                existingUser.setUsername(baseUsername);
            }
        }

        // Save the updated user
        userRepository.save(existingUser);

        // Send email
        if (!currentUser.getUsername().equals(existingUser.getUsername())) {
            // Send email with password to use
            EmailRequestDTO emailRequest = new  EmailRequestDTO();
            emailRequest.setTo(existingUser.getEmail());
            emailRequest.setSubject("Welcome to IMS again!");
            emailRequest.setTemplateName(accountInformationTemplate);

            Map<String, Object> model = Map.of(
                "username", existingUser.getUsername(),
                "password", "Your password is unchanged"
            );
            emailRequest.setVariables(model);
            emailService.sendEmailAsync(emailRequest);
        }

        // Return
        return userMapper.toInformationDTO(existingUser);
    }

    @Override
    public boolean changePassword(ChangePasswordDTO request) {
        // Retrieve curent user ID from security context
        UserDetails currentUser = UserHelpers.getCurrentUser();
        if (currentUser == null) {
            throw new IllegalStateException("User is not authenticated");
        }

        // Fetch the user entity
        User user = userRepository.findByUsername(currentUser.getUsername())
               .orElseThrow(() -> new IllegalArgumentException("User not found"));

        // Verify that the old password matches
        if (!passwordService.matchHashedPassword(request.getOldPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Old password is incorrect");
        }

        // Ensure new password and confirm password match
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("New password and confirm password do not match");
        }

        // Hash the new password and update
        String hashedNewPassword = passwordService.hashPassword(request.getNewPassword());
        user.setPassword(hashedNewPassword);

        // Save the updated user
        userRepository.save(user);
        return true;
    }

    @Override
    public boolean toggleActiveStatus(UUID id, boolean isActive) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        user.setActive(isActive);
        userRepository.save(user);
        return true;
    }
    
}
