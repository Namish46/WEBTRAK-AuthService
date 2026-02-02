package com.webtrak.auth.service;

import com.webtrak.auth.config.JwtUtil;
import com.webtrak.auth.dto.*;
import com.webtrak.auth.entity.Role;
import com.webtrak.auth.entity.RoleType;
import com.webtrak.auth.entity.User;
import com.webtrak.auth.entity.UserStatus;
import com.webtrak.auth.entity.UserType;
import com.webtrak.auth.exception.BadRequestException;
import com.webtrak.auth.exception.UnauthorizedException;
import com.webtrak.auth.repository.RoleRepository;
import com.webtrak.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Transactional
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new UnauthorizedException("Account is not active");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password");
        }
        String token = jwtUtil.generateToken(
                user.getId(),
                user.getEmail(),
                user.getRoles().stream().map(Role::getName).toList()
        );
        List<String> roles = user.getRoles().stream().map(r -> r.getName().name()).toList();
        return AuthResponse.builder()
                .token(token)
                .userId(user.getId())
                .email(user.getEmail())
                .roles(roles)
                .build();
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already registered");
        }
        if (request.getEmployeeId() != null && !request.getEmployeeId().isBlank()
                && userRepository.existsByEmployeeId(request.getEmployeeId())) {
            throw new BadRequestException("Employee ID already exists");
        }
        Set<Role> roles = resolveRoles(request.getRoles());
        if (roles.isEmpty()) {
            roles = Set.of(roleRepository.findByName(RoleType.EMPLOYEE).orElseThrow());
        }
        User user = User.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .employeeId(request.getEmployeeId())
                .status(UserStatus.ACTIVE)
                .userType(request.getUserType())
                .roles(roles)
                .build();
        user = userRepository.save(user);
        String token = jwtUtil.generateToken(
                user.getId(),
                user.getEmail(),
                user.getRoles().stream().map(Role::getName).toList()
        );
        List<String> roleNames = user.getRoles().stream().map(r -> r.getName().name()).toList();
        return AuthResponse.builder()
                .token(token)
                .userId(user.getId())
                .email(user.getEmail())
                .roles(roleNames)
                .build();
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BadRequestException("User not found"));
        return toUserResponse(user);
    }

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already registered");
        }
        if (request.getEmployeeId() != null && !request.getEmployeeId().isBlank()
                && userRepository.existsByEmployeeId(request.getEmployeeId())) {
            throw new BadRequestException("Employee ID already exists");
        }
        Set<Role> roles = resolveRoles(request.getRoles());
        if (roles.isEmpty()) {
            throw new BadRequestException("At least one role is required");
        }
        User user = User.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .employeeId(request.getEmployeeId())
                .status(request.getStatus())
                .userType(request.getUserType())
                .roles(roles)
                .build();
        user = userRepository.save(user);
        return toUserResponse(user);
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new BadRequestException("User not found"));
        return toUserResponse(user);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream().map(this::toUserResponse).collect(Collectors.toList());
    }

    private Set<Role> resolveRoles(Set<String> roleNames) {
        if (roleNames == null || roleNames.isEmpty()) return new HashSet<>();
        Set<Role> roles = new HashSet<>();
        for (String name : roleNames) {
            RoleType type = RoleType.valueOf(name.toUpperCase());
            roleRepository.findByName(type).ifPresent(roles::add);
        }
        return roles;
    }

    private UserResponse toUserResponse(User user) {
        Set<String> roleNames = user.getRoles().stream().map(r -> r.getName().name()).collect(Collectors.toSet());
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .employeeId(user.getEmployeeId())
                .status(user.getStatus())
                .userType(user.getUserType())
                .roles(roleNames)
                .createdAt(user.getCreatedAt())
                .build();
    }
}
