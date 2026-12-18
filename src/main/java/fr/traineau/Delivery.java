package fr.traineau;

import java.time.Instant;

/**
 * Validated delivery entry parsed from a CSV line.
 */
public record Delivery(
        int lineNumber,
        Instant timestampUtc,
        String sleighCode,
        String city,
        int giftCount
) {}
