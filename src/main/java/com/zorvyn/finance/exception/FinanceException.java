package com.zorvyn.finance.exception;

import com.zorvyn.finance.constant.ErrorCodeEnum;
import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Custom exception for finance domain errors.
 * 
 * Encapsulates application error with structured error code, message, and HTTP status
 * for consistent error handling and API responses.
 * 
 * Usage examples:
 * <pre>
 * throw new FinanceException(ErrorCodeEnum.RESOURCE_NOT_FOUND, HttpStatus.NOT_FOUND);
 * throw new FinanceException(
 *     ErrorCodeEnum.RESOURCE_NOT_FOUND.getErrorCode(),
 *     ErrorCodeEnum.RESOURCE_NOT_FOUND.getErrorMessage(),
 *     HttpStatus.NOT_FOUND
 * );
 * throw new FinanceException(ErrorCodeEnum.DUPLICATE_EMAIL, "Custom message", HttpStatus.BAD_REQUEST);
 * </pre>
 */
@Getter
public class FinanceException extends RuntimeException {

    private final String errorCode;
    private final String errorMessage;
    private final HttpStatus httpStatus;

    /**
     * Create exception with explicit error code, message, and status.
     * 
     * @param errorCode structured error code (e.g., "FIN-001")
     * @param errorMessage human-readable error message
     * @param httpStatus HTTP status code for the response
     */
    public FinanceException(String errorCode, String errorMessage, HttpStatus httpStatus) {
        super(errorMessage);
        this.errorCode    = errorCode;
        this.errorMessage = errorMessage;
        this.httpStatus   = httpStatus;
    }

    /**
     * Create exception from ErrorCodeEnum (uses default message).
     * 
     * @param errorCodeEnum enum value containing code and message
     * @param httpStatus HTTP status code for the response
     */
    public FinanceException(ErrorCodeEnum errorCodeEnum, HttpStatus httpStatus) {
        super(errorCodeEnum.getErrorMessage());
        this.errorCode    = errorCodeEnum.getErrorCode();
        this.errorMessage = errorCodeEnum.getErrorMessage();
        this.httpStatus   = httpStatus;
    }

    /**
     * Create exception from ErrorCodeEnum with custom message override.
     * 
     * @param errorCodeEnum enum value (provides error code)
     * @param customMessage custom message (overrides enum default)
     * @param httpStatus HTTP status code for the response
     */
    public FinanceException(ErrorCodeEnum errorCodeEnum, String customMessage, HttpStatus httpStatus) {
        super(customMessage);
        this.errorCode    = errorCodeEnum.getErrorCode();
        this.errorMessage = customMessage;
        this.httpStatus   = httpStatus;
    }
}