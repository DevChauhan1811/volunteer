package com.volunteer.service.strategy;

import java.util.Map;
import java.util.function.Supplier;

/**
 * Registry-backed factory resolving {@link OpportunityScoringStrategy} implementations
 * by strategy key without conditional branching.
 */
public final class ScoringStrategyFactory {

    private static final Map<String, Supplier<OpportunityScoringStrategy>> REGISTRY = Map.of(
            "urgency", UrgencyFirstScoringStrategy::new,
            "availability", AvailabilityBalanceScoringStrategy::new,
            "balanced", CompositeImpactScoringStrategy::new
    );

    private ScoringStrategyFactory() {
    }

    /**
     * Returns the requested strategy or defaults to {@link CompositeImpactScoringStrategy}.
     */
    public static OpportunityScoringStrategy resolve(String key) {
        if (key == null || key.isBlank()) {
            return new CompositeImpactScoringStrategy();
        }
        return REGISTRY.getOrDefault(key.trim().toLowerCase(), CompositeImpactScoringStrategy::new).get();
    }
}
