package com.volunteer.service.strategy;

import com.volunteer.model.Opportunity;
import com.volunteer.model.User;
import com.volunteer.model.Volunteer;

/**
 * Composite scoring strategy blending urgency, open capacity, and volunteer impact
 * milestones to recommend balanced, high-value opportunities.
 */
public class CompositeImpactScoringStrategy implements OpportunityScoringStrategy {

    private final OpportunityScoringStrategy urgencyStrategy;
    private final OpportunityScoringStrategy availabilityStrategy;

    public CompositeImpactScoringStrategy() {
        this(new UrgencyFirstScoringStrategy(), new AvailabilityBalanceScoringStrategy());
    }

    public CompositeImpactScoringStrategy(OpportunityScoringStrategy urgencyStrategy,
                                          OpportunityScoringStrategy availabilityStrategy) {
        this.urgencyStrategy = urgencyStrategy;
        this.availabilityStrategy = availabilityStrategy;
    }

    @Override
    public String getStrategyKey() {
        return "balanced";
    }

    @Override
    public String getDisplayName() {
        return "Balanced Impact";
    }

    @Override
    public double score(Opportunity opportunity, User user) {
        if (opportunity == null || opportunity.isFull()) {
            return 0.0;
        }
        double urgency = urgencyStrategy.score(opportunity, user);
        double availability = availabilityStrategy.score(opportunity, user);
        double composite = (urgency * 0.55) + (availability * 0.45);

        // Polymorphic affinity boost for active Volunteers building service hours
        if (user instanceof Volunteer vol && vol.getTotalVerifiedHours() < 10.0) {
            composite = Math.min(100.0, composite + 6.0);
        }
        return Math.round(composite * 10.0) / 10.0;
    }

    @Override
    public String getMatchReason(Opportunity opportunity, User user) {
        if (opportunity == null) {
            return "Unavailable opportunity";
        }
        String category = opportunity.getCategory() != null ? opportunity.getCategory() : "Community";
        return "High-impact " + category + " need • " + opportunity.getAvailableSlots() + " slots open";
    }
}
