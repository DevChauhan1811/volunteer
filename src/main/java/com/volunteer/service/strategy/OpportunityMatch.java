package com.volunteer.service.strategy;

import com.volunteer.model.Opportunity;

/**
 * Immutable value object pairing an {@link Opportunity} with its polymorphic match score and rationale.
 */
public record OpportunityMatch(
        Opportunity opportunity,
        int matchScore,
        String strategyKey,
        String strategyName,
        String matchReason
) implements Comparable<OpportunityMatch> {

    @Override
    public int compareTo(OpportunityMatch other) {
        return Integer.compare(other.matchScore, this.matchScore);
    }
}
