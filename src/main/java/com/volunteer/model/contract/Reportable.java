package com.volunteer.model.contract;

import java.util.Map;

/**
 * Polymorphic contract allowing heterogeneous domain entities to produce
 * human-readable summaries and structured export payloads without type casting.
 */
public interface Reportable {

    /**
     * Returns a concise single-line summary suitable for logs, reports, and exports.
     */
    String toSummaryLine();

    /**
     * Returns a structured key-value representation suitable for JSON/CSV reporting.
     */
    Map<String, Object> toSummaryMap();
}
