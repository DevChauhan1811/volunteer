package com.volunteer.exception;

/**
 * Exception thrown when a requested domain resource (user, opportunity, signup, hours)
 * cannot be located in persistent storage.
 */
public class ResourceNotFoundException extends PlatformException {

    private final String resourceType;
    private final Object resourceId;

    public ResourceNotFoundException(String resourceType, Object resourceId) {
        super(resourceType + " #" + resourceId + " was not found.");
        this.resourceType = resourceType;
        this.resourceId = resourceId;
    }

    public ResourceNotFoundException(String message) {
        super(message);
        this.resourceType = "Resource";
        this.resourceId = null;
    }

    public String getResourceType() {
        return resourceType;
    }

    public Object getResourceId() {
        return resourceId;
    }

    @Override
    public int getHttpStatusCode() {
        return 404;
    }

    @Override
    public String getDomainErrorCode() {
        return "RESOURCE_NOT_FOUND";
    }
}
