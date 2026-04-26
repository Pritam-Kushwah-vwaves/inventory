package com.smartretail.smart_retail_inventory.controller.impl;

import com.smartretail.smart_retail_inventory.Model.User;
import com.smartretail.smart_retail_inventory.Service.AuthService;
import com.smartretail.smart_retail_inventory.controller.AuthController;
import com.smartretail.smart_retail_inventory.dto.AuthResponse;
import com.smartretail.smart_retail_inventory.dto.LoginRequest;
import com.smartretail.smart_retail_inventory.dto.SignupRequest;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
@Tag(name = "Authentication", description = "User signup and login APIs")
public class AuthControllerImpl implements AuthController {

    private final AuthService authService;

    @Override
    public ResponseEntity<User> signup(@Valid SignupRequest request) {
        log.info("REST request to signup user: {}", request.getUsername());
        User created = authService.registerStaffUser(
                request.getUsername(),
                request.getEmail(),
                request.getFullName(),
                request.getPassword()
        );
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @Override
    public ResponseEntity<AuthResponse> login(@Valid LoginRequest request) {
        log.info("REST request to login user: {}", request.getUsername());
        AuthResponse response = authService.authenticate(request.getUsername(), request.getPassword());
        // With HTTP Basic, the client should also send credentials via Authorization header.
        return ResponseEntity.ok(response);
    }
}

