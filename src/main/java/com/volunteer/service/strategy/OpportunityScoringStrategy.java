package com.volunteer.service.strategy;

import com.volunteer.model.Opportunity;
import com.volunteer.model.User;

/**
 * Strategy interface for polymorphic volunteer-opportunity ranking and recommendation.
 * Implementations encapsulate distinct matching heuristics without modifying callers.
 */
public interface OpportunityScoringStrategy {

    /**
     * Stable identifier used by API and UI strategy selectors.
     */
    String getStrategyKey();

    /**
     * Human-readable label describing the active matching algorithm.
     */
    String getDisplayName();

    /**
     * Computes a normalized match score in the range [0.0, 100.0].
     */
    double score(Opportunity opportunity, User user);

    /**
     * Explains why the opportunity received its score under this strategy.
     */
    String getMatchReason(Opportunity opportunity, User user);
}
