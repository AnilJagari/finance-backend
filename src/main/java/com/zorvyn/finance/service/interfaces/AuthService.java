package com.zorvyn.finance.service.interfaces;

import com.zorvyn.finance.dto.request.LoginRequest;
import com.zorvyn.finance.dto.response.AuthResponse;

/**
 * Authentication service for user login and JWT token generation.
 */
public interface AuthService {
    /**
     * Authenticate user credentials and issue JWT token.
     * 
     * @param request login credentials (email and password)
     * @return authentication response with JWT token and user info
     * @throws FinanceException if credentials are invalid or account is inactive
     */
    AuthResponse login(LoginRequest request);
}
