package com.zorvyn.finance.service.interfaces;

import com.zorvyn.finance.dto.request.RegisterRequest;
import com.zorvyn.finance.dto.request.UpdateUserRequest;
import com.zorvyn.finance.dto.response.UserResponse;

import java.util.List;

/**
 * User management service for CRUD operations.
 * 
 * Note: User roles are immutable after creation to prevent privilege escalation.
 */
public interface UserService {
    /**
     * Create a new user account.
     * 
     * @param request registration details including email, name, password, and role
     * @return created user response
     * @throws FinanceException if email already exists
     */
    UserResponse createUser(RegisterRequest request);

    /**
     * Retrieve a user by ID.
     * 
     * @param id user identifier
     * @return user response
     * @throws FinanceException if user not found
     */
    UserResponse getUserById(Long id);

    /**
     * Retrieve all users (active and inactive).
     * 
     * @return list of all users
     */
    List<UserResponse> getAllUsers();

    /**
     * Update user profile (name and active status only).
     * 
     * Role cannot be changed after creation to prevent privilege escalation.
     * 
     * @param id user identifier
     * @param request update details
     * @return updated user response
     * @throws FinanceException if user not found
     */
    UserResponse updateUser(Long id, UpdateUserRequest request);

    /**
     * Soft-delete a user (marks inactive).
     * 
     * Records are preserved for audit trail.
     * 
     * @param id user identifier
     * @throws FinanceException if user not found
     */
    void deleteUser(Long id);
}
