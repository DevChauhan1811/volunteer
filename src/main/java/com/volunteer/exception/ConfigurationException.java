package com.volunteer.exception;

/**
 * Exception thrown when application or database configuration cannot be loaded or is invalid.
 */
public class ConfigurationException extends PlatformException {

    public ConfigurationException(String message) {
        super(message);
    }

    public ConfigurationException(String message, Throwable cause) {
        super(message, cause);
    }

    @Override
    public int getHttpStatusCode() {
        return 500;
    }

    @Override
    public String getDomainErrorCode() {
        return "CONFIGURATION_ERROR";
    }
}
