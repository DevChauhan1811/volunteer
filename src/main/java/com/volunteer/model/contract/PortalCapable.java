package com.volunteer.model.contract;

import java.util.List;

/**
 * Interface-driven contract defining role-based portal presentation and authorization behavior.
 * Implemented polymorphically by user subtypes to eliminate role-switching conditionals.
 */
public interface PortalCapable {

    /**
     * Returns the stable portal route key (e.g., "admin", "organization", "volunteer").
     */
    String getPortalKey();

    /**
     * Returns the localized title displayed in the portal header.
     */
    String getDashboardTitle();

    /**
     * Returns a role-tailored welcome message for the authenticated user.
     */
    String getDashboardWelcomeMessage();

    /**
     * Returns the list of capability keys granted to this user role.
     */
    List<String> getPermittedCapabilities();

    /**
     * Evaluates whether this actor is permitted to execute the given action key.
     */
    boolean canPerformAction(String actionKey);

    /**
     * Returns the hex color token representing this actor's badge across desktop and web UIs.
     */
    String getRoleBadgeColorHex();
}
