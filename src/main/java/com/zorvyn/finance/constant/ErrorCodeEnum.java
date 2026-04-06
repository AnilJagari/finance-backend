package com.zorvyn.finance.constant;

public enum ErrorCodeEnum {

    // ─── Generic ──────────────────────────────────────────────────────────────
    GENERIC_ERROR("FIN-999", "An unexpected error occurred. Please try again later"),

    // ─── User Fields ──────────────────────────────────────────────────────────
    FULL_NAME_BLANK("FIN-001", "fullName must not be blank"),
    FULL_NAME_TOO_SHORT("FIN-002", "fullName must be at least 2 characters"),
    FULL_NAME_TOO_LONG("FIN-003", "fullName must not exceed 100 characters"),

    EMAIL_BLANK("FIN-004", "email must not be blank"),
    EMAIL_INVALID("FIN-005", "email must be a valid email address"),

    PASSWORD_BLANK("FIN-006", "password must not be blank"),
    PASSWORD_TOO_SHORT("FIN-007", "password must be at least 6 characters"),

    ROLE_NULL("FIN-008", "role must not be null (VIEWER, ANALYST, ADMIN)"),
    ROLE_INVALID("FIN-009", "role must be one of: VIEWER, ANALYST, ADMIN"),

    ACTIVE_INVALID("FIN-010", "active must be true or false"),

    // ─── Financial Record Fields ───────────────────────────────────────────────
    AMOUNT_NULL("FIN-011", "amount must not be null"),
    AMOUNT_INVALID("FIN-012", "amount must be greater than zero"),
    AMOUNT_FORMAT_INVALID("FIN-013", "amount format is invalid (max 13 digits, 2 decimals)"),

    TYPE_NULL("FIN-014", "type must not be null (INCOME or EXPENSE)"),
    TYPE_INVALID("FIN-015", "type must be one of: INCOME, EXPENSE"),

    CATEGORY_BLANK("FIN-016", "category must not be blank"),
    CATEGORY_TOO_LONG("FIN-017", "category must not exceed 100 characters"),

    DATE_NULL("FIN-018", "date must not be null (format: yyyy-MM-dd)"),

    NOTES_TOO_LONG("FIN-019", "notes must not exceed 500 characters"),

    // ─── Auth / Business Logic ────────────────────────────────────────────────
    INVALID_CREDENTIALS("FIN-020", "Invalid email or password"),
    DUPLICATE_EMAIL("FIN-021", "A user with this email already exists"),
    RESOURCE_NOT_FOUND("FIN-022", "The requested resource was not found"),
    ACCESS_DENIED("FIN-023", "You do not have permission to perform this action"),
    ACCOUNT_INACTIVE("FIN-024", "This user account is inactive"),
    UNKNOWN_FIELDS("FIN-025", "Request contains unknown fields that are not allowed"),
    MALFORMED_JSON("FIN-026", "Request body contains invalid JSON syntax");

    private final String errorCode;
    private final String errorMessage;

    ErrorCodeEnum(String errorCode, String errorMessage) {
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}