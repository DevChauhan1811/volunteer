package com.volunteer.exception;

/**
 * Exception thrown when an entity lifecycle transition violates domain workflow rules
 * (e.g., cancelling an already cancelled signup or re-verifying finalized hours).
 */
public class InvalidStateTransitionException extends PlatformException {

    private final String currentState;
    private final String targetState;

    public InvalidStateTransitionException(String message) {
        super(message);
        this.currentState = null;
        this.targetState = null;
    }

    public InvalidStateTransitionException(String currentState, String targetState) {
        super("Invalid state transition from " + currentState + " to " + targetState + ".");
        this.currentState = currentState;
        this.targetState = targetState;
    }

    public String getCurrentState() {
        return currentState;
    }

    public String getTargetState() {
        return targetState;
    }

    @Override
    public int getHttpStatusCode() {
        return 422;
    }

    @Override
    public String getDomainErrorCode() {
        return "INVALID_STATE_TRANSITION";
    }
}
