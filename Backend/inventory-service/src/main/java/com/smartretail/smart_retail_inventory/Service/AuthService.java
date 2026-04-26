package com.smartretail.smart_retail_inventory.Service;

import com.smartretail.smart_retail_inventory.Model.User;
import com.smartretail.smart_retail_inventory.dto.AuthResponse;

public interface AuthService {

    User registerStaffUser(String username, String email, String fullName, String rawPassword);

    /**
     * Simple authentication check for login endpoint.
     * Returns the User if credentials are valid, otherwise throws.
     */
    AuthResponse authenticate(String username, String rawPassword);
}

