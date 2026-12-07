package com.volunteer.exception;

/**
 * Base custom domain exception for the Volunteer Management Platform.
 * All domain-specific business exceptions inherit from this class and override
 * {@link #getHttpStatusCode()} and {@link #getErrorCode()} polymorphically.
 */
public class PlatformException extends Exception {

    public PlatformException(String message) {
        super(message);
    }

    public PlatformException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Returns the semantic HTTP status code associated with this domain error.
     */
    public int getHttpStatusCode() {
        return 500;
    }

    /**
     * Returns a stable machine-readable domain error code.
     */
    public String getDomainErrorCode() {
        return "PLATFORM_ERROR";
    }
}
