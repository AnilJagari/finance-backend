package com.zorvyn.finance.model;

/**
 * User role hierarchy for authorization control.
 * 
 * - VIEWER: Read-only access to dashboards and financial records
 * - ANALYST: VIEWER permissions + ability to analyze data
 * - ADMIN: Full access including user management and record mutations
 */
public enum Role {
    VIEWER,
    ANALYST,
    ADMIN
}
