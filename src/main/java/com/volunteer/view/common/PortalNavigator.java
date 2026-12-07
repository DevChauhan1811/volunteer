package com.volunteer.view.common;

import com.volunteer.exception.UnauthorizedException;
import com.volunteer.model.Admin;
import com.volunteer.model.Organization;
import com.volunteer.model.User;
import com.volunteer.model.Volunteer;
import com.volunteer.view.admin.AdminDashboard;
import com.volunteer.view.organization.OrganizationDashboard;
import com.volunteer.view.volunteer.VolunteerDashboard;

import javax.swing.JFrame;
import java.util.Map;
import java.util.function.Function;

/**
 * Interface-driven polymorphic portal router mapping {@link User} subtypes
 * to their respective Swing dashboard frames without role switch statements.
 */
public final class PortalNavigator {

    private static final Map<String, Function<User, JFrame>> PORTAL_ROUTES = Map.of(
            "admin", user -> new AdminDashboard((Admin) user),
            "organization", user -> new OrganizationDashboard((Organization) user),
            "volunteer", user -> new VolunteerDashboard((Volunteer) user)
    );

    private PortalNavigator() {
    }

    /**
     * Instantiates and returns the Swing dashboard matching {@link User#getPortalKey()}.
     */
    public static JFrame createDashboardFor(User user) throws UnauthorizedException {
        if (user == null) {
            throw new UnauthorizedException("Cannot open portal without an authenticated user.");
        }
        Function<User, JFrame> factory = PORTAL_ROUTES.get(user.getPortalKey());
        if (factory == null) {
            throw new UnauthorizedException("No dashboard portal registered for role: " + user.getRole());
        }
        return factory.apply(user);
    }
}
