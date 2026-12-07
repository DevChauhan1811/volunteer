package com.volunteer.service.strategy;

import com.volunteer.model.Opportunity;
import com.volunteer.model.User;

/**
 * Scoring strategy prioritizing opportunities with generous open volunteer capacity
 * so team-oriented events receive balanced participation.
 */
public class AvailabilityBalanceScoringStrategy implements OpportunityScoringStrategy {

    @Override
    public String getStrategyKey() {
        return "availability";
    }

    @Override
    public String getDisplayName() {
        return "High Availability";
    }

    @Override
    public double score(Opportunity opportunity, User user) {
        if (opportunity == null || opportunity.isFull()) {
            return 0.0;
        }
        int capacity = Math.max(1, opportunity.getCapacity());
        double openRatio = (double) opportunity.getAvailableSlots() / capacity;
        double groupBonus = Math.min(25.0, opportunity.getAvailableSlots() * 1.0);
        return Math.min(100.0, Math.round((openRatio * 75.0 + groupBonus) * 10.0) / 10.0);
    }

    @Override
    public String getMatchReason(Opportunity opportunity, User user) {
        if (opportunity == null) {
            return "Unavailable opportunity";
        }
        return opportunity.getAvailableSlots() + " open volunteer spots available";
    }
}
