package com.volunteer.app;

import com.volunteer.model.Admin;
import com.volunteer.model.Opportunity;
import com.volunteer.model.Organization;
import com.volunteer.model.User;
import com.volunteer.model.Volunteer;
import com.volunteer.model.contract.PortalCapable;
import com.volunteer.model.contract.Reportable;
import com.volunteer.model.enums.AccountStatus;
import com.volunteer.model.enums.ApprovalStatus;
import com.volunteer.service.strategy.AvailabilityBalanceScoringStrategy;
import com.volunteer.service.strategy.CompositeImpactScoringStrategy;
import com.volunteer.service.strategy.OpportunityScoringStrategy;
import com.volunteer.service.strategy.UrgencyFirstScoringStrategy;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Diagnostic demonstration class showcasing:
 * 1. Inheritance & Abstract Base Class ({@link User} -> {@link Admin}, {@link Organization}, {@link Volunteer})
 * 2. Interface-Driven Design ({@link PortalCapable}, {@link Reportable}, {@link OpportunityScoringStrategy})
 * 3. Runtime Polymorphism & Strategy Pattern
 */
public class OopDemo {

    public static void main(String[] args) {
        System.out.println("==========================================================");
        System.out.println("  OOP, INTERFACE-DRIVEN DESIGN & POLYMORPHISM DEMO");
        System.out.println("==========================================================");

        List<User> userRoster = List.of(
                new Admin(1L, "Sarah Connor", "admin@platform.com", "hash_admin", AccountStatus.ACTIVE),
                new Organization(2L, "EcoAction Society", "contact@ecoaction.org", "hash_org", AccountStatus.ACTIVE,
                        10L, "EcoAction Society", "Community environmental protection", "contact@ecoaction.org"),
                new Volunteer(3L, "David Miller", "david@example.com", "hash_vol", AccountStatus.ACTIVE)
        );

        for (PortalCapable actor : userRoster) {
            System.out.println("\n[Portal: " + actor.getPortalKey() + " | Title: " + actor.getDashboardTitle() + "]");
            System.out.println("  > Welcome Msg:  " + actor.getDashboardWelcomeMessage());
            System.out.println("  > Badge Color:  " + actor.getRoleBadgeColorHex());
            System.out.println("  > Capabilities: " + actor.getPermittedCapabilities());
        }

        Opportunity sampleOpp = new Opportunity(
                101L, 10L, "Riverbank Reforestation", "Plant 200 native trees.", "Environment",
                LocalDate.now().plusDays(3), LocalTime.of(9, 0), LocalTime.of(13, 0),
                "Riverside Park", 20, ApprovalStatus.APPROVED
        );
        sampleOpp.setCurrentSignups(17);

        List<Reportable> reportables = List.of(userRoster.get(0), userRoster.get(2), sampleOpp);
        System.out.println("\n--- Polymorphic Reportable Summaries ---");
        for (Reportable item : reportables) {
            System.out.println("  • " + item.toSummaryLine());
        }

        List<OpportunityScoringStrategy> strategies = List.of(
                new UrgencyFirstScoringStrategy(),
                new AvailabilityBalanceScoringStrategy(),
                new CompositeImpactScoringStrategy()
        );
        System.out.println("\n--- Polymorphic Scoring Strategies ---");
        User volunteer = userRoster.get(2);
        for (OpportunityScoringStrategy strategy : strategies) {
            System.out.printf("  • [%s] Score: %.1f%% — %s%n",
                    strategy.getDisplayName(),
                    strategy.score(sampleOpp, volunteer),
                    strategy.getMatchReason(sampleOpp, volunteer));
        }

        System.out.println("\n==========================================================");
        System.out.println("  Polymorphic dynamic dispatch executed successfully!");
        System.out.println("==========================================================");
    }
}
