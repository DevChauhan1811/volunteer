package com.volunteer.service;

import com.volunteer.app.OopDemo;
import com.volunteer.exception.AuthenticationException;
import com.volunteer.exception.CapacityExceededException;
import com.volunteer.exception.ConfigurationException;
import com.volunteer.exception.DatabaseException;
import com.volunteer.exception.DuplicateResourceException;
import com.volunteer.exception.InvalidStateTransitionException;
import com.volunteer.exception.PlatformException;
import com.volunteer.exception.ResourceNotFoundException;
import com.volunteer.exception.UnauthorizedException;
import com.volunteer.exception.ValidationException;
import com.volunteer.model.Admin;
import com.volunteer.model.Opportunity;
import com.volunteer.model.Organization;
import com.volunteer.model.Signup;
import com.volunteer.model.User;
import com.volunteer.model.Volunteer;
import com.volunteer.model.VolunteerHours;
import com.volunteer.model.contract.Identifiable;
import com.volunteer.model.contract.PortalCapable;
import com.volunteer.model.contract.Reportable;
import com.volunteer.model.enums.AccountStatus;
import com.volunteer.model.enums.ApprovalStatus;
import com.volunteer.model.enums.RegistrationStatus;
import com.volunteer.model.enums.VerificationStatus;
import com.volunteer.service.impl.OpportunityServiceImpl;
import com.volunteer.service.strategy.AvailabilityBalanceScoringStrategy;
import com.volunteer.service.strategy.CompositeImpactScoringStrategy;
import com.volunteer.service.strategy.OpportunityMatch;
import com.volunteer.service.strategy.OpportunityScoringStrategy;
import com.volunteer.service.strategy.ScoringStrategyFactory;
import com.volunteer.service.strategy.UrgencyFirstScoringStrategy;
import com.volunteer.util.DatabaseConnection;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Automated JUnit 5 suite verifying interface-driven design, runtime polymorphism,
 * polymorphic domain exceptions, strategy ranking, and connection pool telemetry
 * without requiring an external MySQL instance.
 */
public class OopAndExceptionArchitectureTest {

    @Test
    @DisplayName("Interface-Driven Design: Users implement Identifiable, PortalCapable, and Reportable polymorphically")
    public void testUserPolymorphicContracts() {
        User admin = new Admin(1L, "Ada Admin", "ada@platform.com", "hash", AccountStatus.ACTIVE);
        User org = new Organization(2L, "Green Earth", "org@green.org", "hash", AccountStatus.ACTIVE,
                42L, "Green Earth", "Eco", "org@green.org");
        User vol = new Volunteer(3L, "Sam Volunteer", "sam@vol.org", "hash", AccountStatus.ACTIVE);

        List<PortalCapable> portals = List.of(admin, org, vol);
        assertEquals(List.of("admin", "organization", "volunteer"),
                portals.stream().map(PortalCapable::getPortalKey).toList());

        assertTrue(admin.canManageOrganization(42L));
        assertTrue(org.canManageOrganization(42L));
        assertFalse(org.canManageOrganization(99L));
        assertFalse(vol.canManageOrganization(42L));

        for (User u : List.of(admin, org, vol)) {
            assertInstanceOf(Identifiable.class, u);
            assertInstanceOf(Reportable.class, u);
            assertNotNull(u.toSummaryLine());
            assertTrue(u.toSummaryMap().containsKey("portalKey"));
        }
    }

    @Test
    @DisplayName("Reportable Entities: Domain models produce non-empty summaries and maps")
    public void testDomainReportableContracts() {
        Opportunity opp = new Opportunity(10L, 42L, "Park Cleanup", "Clean local trails", "Environment",
                LocalDate.now().plusDays(5), LocalTime.of(9, 0), LocalTime.of(12, 0), "Central Park", 20, ApprovalStatus.APPROVED);
        Signup signup = new Signup(20L, 3L, 10L, RegistrationStatus.REGISTERED);
        VolunteerHours hours = new VolunteerHours(30L, 3L, 10L, 3.5, LocalDate.now(), "Planted trees", VerificationStatus.PENDING);

        List<Reportable> items = List.of(opp, signup, hours);
        for (Reportable r : items) {
            assertFalse(r.toSummaryLine().isBlank());
            assertFalse(r.toSummaryMap().isEmpty());
        }
    }

    @Test
    @DisplayName("Custom Domain Exceptions: Polymorphic HTTP status codes and domain error codes")
    public void testPolymorphicDomainExceptions() {
        List<PlatformException> exceptions = List.of(
                new ValidationException("email", "Invalid email"),
                new AuthenticationException("Bad credentials"),
                new UnauthorizedException("Forbidden"),
                new ResourceNotFoundException("Opportunity", 99L),
                new DuplicateResourceException("Already registered"),
                new CapacityExceededException(10L, 25),
                new InvalidStateTransitionException("CANCELLED", "REGISTERED"),
                new DatabaseException("DB error"),
                new ConfigurationException("Config error")
        );

        int[] expectedStatuses = {400, 401, 403, 404, 409, 409, 422, 500, 500};
        for (int i = 0; i < exceptions.size(); i++) {
            PlatformException ex = exceptions.get(i);
            assertEquals(expectedStatuses[i], ex.getHttpStatusCode(), ex.getClass().getSimpleName());
            assertNotNull(ex.getDomainErrorCode());
            assertFalse(ex.getDomainErrorCode().isBlank());
        }
    }

    @Test
    @DisplayName("Strategy Pattern: Polymorphic scoring strategies rank opportunities distinctly")
    public void testOpportunityScoringStrategies() {
        Opportunity urgentNearlyFull = new Opportunity(1L, 1L, "Urgent Drive", "Help today", "Disaster Relief",
                LocalDate.now().plusDays(1), LocalTime.of(9, 0), LocalTime.of(12, 0), "Hall A", 10, ApprovalStatus.APPROVED);
        urgentNearlyFull.setCurrentSignups(9); // 1 slot left

        Opportunity wideOpen = new Opportunity(2L, 1L, "Open Planting", "Group event", "Environment",
                LocalDate.now().plusDays(25), LocalTime.of(9, 0), LocalTime.of(12, 0), "Park B", 40, ApprovalStatus.APPROVED);
        wideOpen.setCurrentSignups(2); // 38 slots left

        Volunteer vol = new Volunteer(3L, "Sam", "sam@vol.org", "hash", AccountStatus.ACTIVE);
        OpportunityServiceImpl service = new OpportunityServiceImpl(null, null, null);

        OpportunityScoringStrategy urgency = ScoringStrategyFactory.resolve("urgency");
        assertInstanceOf(UrgencyFirstScoringStrategy.class, urgency);
        List<OpportunityMatch> urgencyRanked = service.rankOpportunities(List.of(wideOpen, urgentNearlyFull), vol, urgency);
        assertEquals(urgentNearlyFull.getId(), urgencyRanked.get(0).opportunity().getId());

        OpportunityScoringStrategy availability = ScoringStrategyFactory.resolve("availability");
        assertInstanceOf(AvailabilityBalanceScoringStrategy.class, availability);
        List<OpportunityMatch> openRanked = service.rankOpportunities(List.of(urgentNearlyFull, wideOpen), vol, availability);
        assertEquals(wideOpen.getId(), openRanked.get(0).opportunity().getId());

        OpportunityScoringStrategy balanced = ScoringStrategyFactory.resolve("unknown-fallback");
        assertInstanceOf(CompositeImpactScoringStrategy.class, balanced);
        assertEquals(2, service.rankOpportunities(List.of(urgentNearlyFull, wideOpen), vol, balanced).size());
    }

    @Test
    @DisplayName("Connection Pool Telemetry & OOP Demo execute cleanly")
    public void testConnectionPoolTelemetryAndOopDemo() {
        Map<String, Object> metrics = DatabaseConnection.getPoolMetrics();
        assertEquals(10, metrics.get("maxPoolSize"));
        assertDoesNotThrow(() -> OopDemo.main(new String[0]));
    }
}
