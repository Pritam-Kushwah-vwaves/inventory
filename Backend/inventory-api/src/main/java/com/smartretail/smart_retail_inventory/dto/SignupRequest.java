package com.smartretail.smart_retail_inventory.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SignupRequest {

    @NotBlank
    @Size(min = 3, max = 50)
    private String username;

    @Email
    private String email;

    @Size(max = 200)
    private String fullName;

    @NotBlank
    @Size(min = 6, max = 100)
    private String password;
}

