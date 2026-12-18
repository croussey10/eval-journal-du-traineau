package fr.traineau;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.counting;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.joining;
import static java.util.stream.Collectors.summingInt;

/**
 * Pure Stream-based functions that compute each section of the night delivery report.
 */
public final class NightReport {

    private static final Instant WINDOW_START_UTC = Instant.parse("2026-12-24T18:00:00Z");
    private static final Instant WINDOW_END_UTC = Instant.parse("2026-12-25T06:00:00Z");
    private static final List<String> ERROR_REASONS_ORDER = List.of("format", "horodatage", "code", "cadeaux");

    private NightReport() {}

    /**
     * Checks rule R4: delivery timestamp must be within [2026-12-24T18:00:00Z, 2026-12-25T06:00:00Z).
     */
    public static boolean isWithinDeliveryWindow(Delivery delivery) {
        return !delivery.timestampUtc().isBefore(WINDOW_START_UTC)
                && delivery.timestampUtc().isBefore(WINDOW_END_UTC);
    }

    /**
     * Point 1: total in-window deliveries, plus the first 5 and last 5 in chronological UTC order.
     */
    public static String formatNightDeliveries(List<Delivery> inWindowDeliveries) {
        List<Delivery> sortedChronologically = inWindowDeliveries.stream()
                .sorted(Comparator.comparing(Delivery::timestampUtc).thenComparingInt(Delivery::lineNumber))
                .toList();

        String firstFive = sortedChronologically.stream()
                .limit(5)
                .map(NightReport::formatDeliveryLine)
                .collect(joining("\n"));

        String lastFive = sortedChronologically.stream()
                .skip(Math.max(0, sortedChronologically.size() - 5))
                .map(NightReport::formatDeliveryLine)
                .collect(joining("\n"));

        return "1. Livraisons de la nuit : " + sortedChronologically.size()
                + "\n  5 premières :\n" + firstFive
                + "\n  5 dernières :\n" + lastFive;
    }

    /**
     * Point 2: top 10 cities by total gifts delivered in the window (descending count, then alphabetical).
     */
    public static String formatTopTenCities(List<Delivery> inWindowDeliveries) {
        String topCities = inWindowDeliveries.stream()
                .collect(groupingBy(Delivery::city, summingInt(Delivery::giftCount)))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(10)
                .map(entry -> "  - " + entry.getKey() + " : " + entry.getValue())
                .collect(joining("\n"));

        return "2. Top 10 des villes :\n" + topCities;
    }

    /**
     * Point 3: total gifts delivered within the delivery window.
     */
    public static String formatTotalGifts(List<Delivery> inWindowDeliveries) {
        int totalGifts = inWindowDeliveries.stream()
                .mapToInt(Delivery::giftCount)
                .sum();
        return "3. Total de cadeaux livrés : " + totalGifts;
    }

    /**
     * Point 4: count of early/late deliveries and the first 5 out-of-window entries in file order.
     */
    public static String formatOutOfWindowDeliveries(List<Delivery> validDeliveries) {
        List<Delivery> outOfWindow = validDeliveries.stream()
                .filter(delivery -> !isWithinDeliveryWindow(delivery))
                .toList();

        long earlyCount = outOfWindow.stream()
                .filter(delivery -> delivery.timestampUtc().isBefore(WINDOW_START_UTC))
                .count();
        long lateCount = outOfWindow.size() - earlyCount;

        String firstFive = outOfWindow.stream()
                .limit(5)
                .map(delivery -> "  - ligne " + delivery.lineNumber()
                        + " | " + delivery.city()
                        + " | " + (delivery.timestampUtc().isBefore(WINDOW_START_UTC) ? "avance" : "retard"))
                .collect(joining("\n"));

        return "4. Hors fenêtre : " + earlyCount + " en avance, " + lateCount + " en retard\n" + firstFive;
    }

    /**
     * Point 5: error counts by reason and the first 5 errors in file order.
     */
    public static String formatErrors(List<ParseError> errors) {
        Map<String, Long> countsByReason = errors.stream()
                .collect(groupingBy(ParseError::reason, counting()));

        String summaryByReason = ERROR_REASONS_ORDER.stream()
                .map(reason -> "  - " + reason + " : " + countsByReason.getOrDefault(reason, 0L))
                .collect(joining("\n"));

        String firstFive = errors.stream()
                .limit(5)
                .map(error -> "  - ligne " + error.lineNumber() + " | " + error.reason())
                .collect(joining("\n"));

        return "5. Erreurs :\n" + summaryByReason + "\n  5 premières :\n" + firstFive;
    }

    /**
     * Orchestrates parsing and combines all 5 report sections into the final report.
     */
    public static String generateReport(List<String> csvLines) {
        List<ParsedLine> parsedLines = CsvParser.parseLines(csvLines);

        List<Delivery> validDeliveries = parsedLines.stream()
                .flatMap(parsed -> parsed.delivery().stream())
                .toList();

        List<Delivery> inWindowDeliveries = validDeliveries.stream()
                .filter(NightReport::isWithinDeliveryWindow)
                .toList();

        List<ParseError> parseErrors = parsedLines.stream()
                .flatMap(parsed -> parsed.error().stream())
                .toList();

        return String.join("\n\n",
                formatNightDeliveries(inWindowDeliveries),
                formatTopTenCities(inWindowDeliveries),
                formatTotalGifts(inWindowDeliveries),
                formatOutOfWindowDeliveries(validDeliveries),
                formatErrors(parseErrors)
        );
    }

    private static String formatDeliveryLine(Delivery delivery) {
        return "  - ligne " + delivery.lineNumber()
                + " | " + delivery.timestampUtc()
                + " | " + delivery.sleighCode()
                + " | " + delivery.city()
                + " | " + delivery.giftCount();
    }
}
