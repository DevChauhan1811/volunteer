package com.volunteer.service.strategy;

import com.volunteer.model.Opportunity;
import com.volunteer.model.User;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Scoring strategy prioritizing time-sensitive events and opportunities
 * approaching full capacity so urgent community needs are filled first.
 */
public class UrgencyFirstScoringStrategy implements OpportunityScoringStrategy {

    @Override
    public String getStrategyKey() {
        return "urgency";
    }

    @Override
    public String getDisplayName() {
        return "Urgency First";
    }

    @Override
    public double score(Opportunity opportunity, User user) {
        if (opportunity == null || opportunity.isFull()) {
            return 0.0;
        }

        double dateUrgency = 40.0;
        if (opportunity.getEventDate() != null) {
            long daysAway = Math.max(0, ChronoUnit.DAYS.between(LocalDate.now(), opportunity.getEventDate()));
            dateUrgency = Math.max(10.0, 60.0 - Math.min(daysAway, 50) * 1.0);
        }

        int capacity = Math.max(1, opportunity.getCapacity());
        double fillRatio = (double) opportunity.getCurrentSignups() / capacity;
        double slotPressure = fillRatio * 40.0;

        return Math.min(100.0, Math.round((dateUrgency + slotPressure) * 10.0) / 10.0);
    }

    @Override
    public String getMatchReason(Opportunity opportunity, User user) {
        if (opportunity == null) {
            return "Unavailable opportunity";
        }
        int remaining = opportunity.getAvailableSlots();
        if (remaining <= 3) {
            return "Almost full (" + remaining + " spots left)";
        }
        if (opportunity.getEventDate() != null) {
            long days = ChronoUnit.DAYS.between(LocalDate.now(), opportunity.getEventDate());
            if (days >= 0 && days <= 7) {
                return "Happening within " + Math.max(1, days) + " day(s)";
            }
        }
        return "Upcoming community schedule priority";
    }
}
