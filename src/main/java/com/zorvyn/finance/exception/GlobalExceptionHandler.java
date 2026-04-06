package com.zorvyn.finance.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;
import com.zorvyn.finance.constant.ErrorCodeEnum;
import com.zorvyn.finance.dto.response.ErrorResponse;

import lombok.extern.slf4j.Slf4j;

/**
 * Global exception handler for REST API error responses.
 * 
 * Intercepts exceptions thrown during request processing and converts them
 * to consistent JSON error responses with appropriate HTTP status codes.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handle malformed JSON or unknown fields in request body.
     * Returns 400 Bad Request.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnknownFields(HttpMessageNotReadableException ex) {

        log.error("Unreadable message: {}", ex.toString(), ex);

        if (ex.getCause() instanceof UnrecognizedPropertyException upe) {
            ErrorResponse body = new ErrorResponse(
                ErrorCodeEnum.UNKNOWN_FIELDS.getErrorCode(),
                ErrorCodeEnum.UNKNOWN_FIELDS.getErrorMessage()
            );
            log.info("Returning error response: status=400, errorCode={}", ErrorCodeEnum.UNKNOWN_FIELDS.getErrorCode());
            return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
        }

        ErrorResponse body = new ErrorResponse(
            ErrorCodeEnum.MALFORMED_JSON.getErrorCode(),
            ErrorCodeEnum.MALFORMED_JSON.getErrorMessage()
        );
        log.info("Returning error response: status=400, errorCode={}", ErrorCodeEnum.MALFORMED_JSON.getErrorCode());
        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handle input validation failures (@Valid, @NotBlank, etc.).
     * Returns 400 Bad Request.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(
            MethodArgumentNotValidException ex) {

        log.error("Validation error: {}", ex.toString(), ex);

        String enumKey = ex.getBindingResult()
                .getFieldErrors()
                .get(0)
                .getDefaultMessage();

        ErrorCodeEnum error = ErrorCodeEnum.valueOf(enumKey);

        ErrorResponse response = new ErrorResponse(
                error.getErrorCode(),
                error.getErrorMessage()
        );

        log.info("Returning error response: status=400, errorCode={}", error.getErrorCode());

        return ResponseEntity.badRequest().body(response);
    }

    /**
     * Handle application business logic exceptions.
     * Returns appropriate HTTP status based on exception.
     */
    @ExceptionHandler(FinanceException.class)
    public ResponseEntity<ErrorResponse> handleFinanceException(FinanceException ex) {

        log.error("FinanceException occurred: {}", ex.toString(), ex);

        HttpStatus status = ex.getHttpStatus();

        ErrorResponse body = new ErrorResponse(
                ex.getErrorCode(),
                ex.getErrorMessage()
        );

        log.info("Returning error response: status={}, errorCode={}", status.value(), ex.getErrorCode());

        return new ResponseEntity<>(body, status);
    }

    /**
     * Handle authentication failures (invalid credentials).
     * Returns 401 Unauthorized.
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentialsException(
            BadCredentialsException ex) {

        log.error("BadCredentialsException occurred: {}", ex.toString(), ex);

        ErrorResponse body = new ErrorResponse(
                ErrorCodeEnum.INVALID_CREDENTIALS.getErrorCode(),
                ErrorCodeEnum.INVALID_CREDENTIALS.getErrorMessage()
        );

        log.info("Returning error response: status=401, errorCode={}", ErrorCodeEnum.INVALID_CREDENTIALS.getErrorCode());

        return new ResponseEntity<>(body, HttpStatus.UNAUTHORIZED);
    }

    /**
     * Fallback handler for any unhandled exceptions.
     * Returns 500 Internal Server Error.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {

        log.error("Generic exception occurred: {}", ex.toString(), ex);

        ErrorResponse body = new ErrorResponse();
        body.setErrorCode(ErrorCodeEnum.GENERIC_ERROR.getErrorCode());
        body.setErrorMessage(ErrorCodeEnum.GENERIC_ERROR.getErrorMessage());

        log.info("Returning error response: status=500, errorCode={}", ErrorCodeEnum.GENERIC_ERROR.getErrorCode());

        return new ResponseEntity<>(body, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}