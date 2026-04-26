package com.smartretail.smart_retail_inventory.controller;

import com.smartretail.smart_retail_inventory.Model.User;
import com.smartretail.smart_retail_inventory.dto.AuthResponse;
import com.smartretail.smart_retail_inventory.dto.LoginRequest;
import com.smartretail.smart_retail_inventory.dto.SignupRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "User signup and login APIs")
public interface AuthController {

    @PostMapping("/signup")
    @Operation(summary = "Register a new user with default USER role")
    ResponseEntity<User> signup(@Valid @RequestBody SignupRequest request);

    @PostMapping("/login")
    @Operation(summary = "Login with username and password")
    ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request);
}

