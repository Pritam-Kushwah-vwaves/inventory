package com.smartretail.smart_retail_inventory.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
@AllArgsConstructor
@Builder
public class AuthResponse {

    private String userName;
    private Set<String> role;
    /** HS256 JWT; send as `Authorization: Bearer <accessToken>`. */
    private String accessToken;
    private String tokenType = "Bearer";
}

