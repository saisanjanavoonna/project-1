// filename: exception/ApiException.java
package com.deloitte.its.userservice.exception;

import org.springframework.http.HttpStatus;

/**
 * Our own exception for broken business rules.
 *   throw new ApiException(HttpStatus.NOT_FOUND, "User not found: 5");
 * GlobalExceptionHandler turns it into a clean JSON response.
 */
public class ApiException extends RuntimeException {

    private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
