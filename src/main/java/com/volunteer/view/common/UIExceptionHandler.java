package com.volunteer.view.common;

import com.volunteer.exception.AuthenticationException;
import com.volunteer.exception.CapacityExceededException;
import com.volunteer.exception.DatabaseException;
import com.volunteer.exception.DuplicateResourceException;
import com.volunteer.exception.InvalidStateTransitionException;
import com.volunteer.exception.PlatformException;
import com.volunteer.exception.ResourceNotFoundException;
import com.volunteer.exception.UnauthorizedException;
import com.volunteer.exception.ValidationException;

import java.awt.Component;
import java.util.concurrent.ExecutionException;

/**
 * Centralized UI exception translator for SwingWorker callbacks.
 * Replaces generic {@code catch (Exception)} blocks with domain-specific
 * {@link PlatformException} mapping and thread-safe interruption handling.
 */
public final class UIExceptionHandler {

    private UIExceptionHandler() {
    }

    /**
     * Extracts a user-friendly message from an {@link ExecutionException} thrown by {@code SwingWorker.get()}.
     */
    public static String extractMessage(ExecutionException ex) {
        Throwable cause = ex.getCause();
        if (cause instanceof ValidationException ve) {
            return "Validation error" + (ve.getFieldName() != null ? " (" + ve.getFieldName() + ")" : "") + ": " + ve.getMessage();
        }
        if (cause instanceof AuthenticationException ae) {
            return "Authentication failed: " + ae.getMessage();
        }
        if (cause instanceof UnauthorizedException ue) {
            return "Access denied: " + ue.getMessage();
        }
        if (cause instanceof ResourceNotFoundException rnfe) {
            return rnfe.getMessage();
        }
        if (cause instanceof DuplicateResourceException dre) {
            return dre.getMessage();
        }
        if (cause instanceof CapacityExceededException cee) {
            return cee.getMessage();
        }
        if (cause instanceof InvalidStateTransitionException iste) {
            return iste.getMessage();
        }
        if (cause instanceof DatabaseException dbe) {
            return "Database error: " + dbe.getMessage();
        }
        if (cause instanceof PlatformException pe) {
            return pe.getMessage();
        }
        return cause != null && cause.getMessage() != null ? cause.getMessage() : "Unexpected execution error.";
    }

    /**
     * Handles {@link ExecutionException} and displays a toast notification on the given parent component.
     */
    public static void handleExecutionException(Component parent, String actionPrefix, ExecutionException ex) {
        String details = extractMessage(ex);
        ToastNotification.showError(parent, (actionPrefix != null && !actionPrefix.isBlank()) ? actionPrefix + ": " + details : details);
    }

    /**
     * Handles {@link InterruptedException} cleanly by restoring the thread's interrupt status.
     */
    public static void handleInterruption(Component parent, InterruptedException ex) {
        Thread.currentThread().interrupt();
        ToastNotification.showWarning(parent, "Operation was cancelled before completion.");
    }
}
