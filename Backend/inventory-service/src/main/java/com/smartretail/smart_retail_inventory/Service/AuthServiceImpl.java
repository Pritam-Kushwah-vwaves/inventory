package com.smartretail.smart_retail_inventory.Service;

import com.smartretail.smart_retail_inventory.Configuration.JwtService;
import com.smartretail.smart_retail_inventory.ExceptionHandling.DuplicateResourceException;
import com.smartretail.smart_retail_inventory.ExceptionHandling.ResourceNotFoundException;
import com.smartretail.smart_retail_inventory.Model.Role;
import com.smartretail.smart_retail_inventory.Model.User;
import com.smartretail.smart_retail_inventory.Repository.RoleRepository;
import com.smartretail.smart_retail_inventory.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.smartretail.smart_retail_inventory.dto.AuthResponse;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    /** Must match a row in ROLES (see data.sql: USER). */
    private static final String DEFAULT_SIGNUP_ROLE = "USER";

    @Override
    @Transactional
    public User registerStaffUser(String username, String email, String fullName, String rawPassword) {
        log.info("Registering new user: {}", username);

        if (userRepository.existsByUsername(username)) {
            throw new DuplicateResourceException("Username already exists: " + username);
        }
        if (email != null && userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email already exists: " + email);
        }

        Role staffRole = roleRepository.findByName(DEFAULT_SIGNUP_ROLE)
                .orElseThrow(() -> new ResourceNotFoundException("Default USER role not found in ROLES"));

        User user = User.builder()
                .username(username)
                .email(email)
                .fullName(fullName)
                .passwordHash(passwordEncoder.encode(rawPassword))
                .active(true)
                .build();
        user.addRole(staffRole);

        return userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse authenticate(String username, String rawPassword) {
        log.info("Authenticating user: {}", username);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new IllegalStateException("User is inactive");
        }

        if (!passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        Set<String> roleNames = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());
        String token = jwtService.generateToken(username, roleNames);

        return AuthResponse.builder()
                .userName(username)
                .role(roleNames)
                .accessToken(token)
                .tokenType("Bearer")
                .build();
    }
}

