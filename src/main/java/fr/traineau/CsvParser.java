package fr.traineau;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

/**
 * Reads UTF-8 delivery CSV files and validates each row against business rules R1, R2, R3 and R5.
 */
public final class CsvParser {

    private static final String TIMESTAMP_REGEX = "\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}(Z|[+-]\\d{2}:\\d{2})";
    private static final String SLEIGH_CODE_REGEX = "SLD-\\d{4}-[A-Z]";
    private static final String DIGITS_ONLY_REGEX = "\\d+";

    private CsvParser() {}

    /**
     * Reads all lines from a UTF-8 file, returning an empty list if reading fails.
     */
    public static List<String> readLines(String filePath) {
        try {
            return Files.readAllLines(Path.of(filePath), StandardCharsets.UTF_8);
        } catch (IOException e) {
            return List.of();
        }
    }

    /**
     * Parses all non-blank data lines, skipping the header (line 1) while preserving 1-based file line numbers.
     */
    public static List<ParsedLine> parseLines(List<String> lines) {
        return IntStream.range(1, lines.size())
                .filter(index -> !lines.get(index).isBlank())
                .mapToObj(index -> parseLine(index + 1, lines.get(index)))
                .toList();
    }

    private static ParsedLine parseLine(int lineNumber, String rawLine) {
        String[] fields = rawLine.split(";", -1);
        if (fields.length != 4) {
            return ParsedLine.invalid(lineNumber, "format");
        }

        Optional<Instant> timestampUtc = parseUtcTimestamp(fields[0]);
        if (timestampUtc.isEmpty()) {
            return ParsedLine.invalid(lineNumber, "horodatage");
        }

        String sleighCode = fields[1];
        if (!sleighCode.matches(SLEIGH_CODE_REGEX)) {
            return ParsedLine.invalid(lineNumber, "code");
        }

        Optional<Integer> giftCount = parsePositiveGiftCount(fields[3]);
        if (giftCount.isEmpty()) {
            return ParsedLine.invalid(lineNumber, "cadeaux");
        }

        Delivery delivery = new Delivery(lineNumber, timestampUtc.get(), sleighCode, fields[2], giftCount.get());
        return ParsedLine.valid(delivery);
    }

    private static Optional<Instant> parseUtcTimestamp(String rawTimestamp) {
        if (!rawTimestamp.matches(TIMESTAMP_REGEX)) {
            return Optional.empty();
        }
        try {
            return Optional.of(OffsetDateTime.parse(rawTimestamp).toInstant());
        } catch (DateTimeParseException e) {
            return Optional.empty();
        }
    }

    private static Optional<Integer> parsePositiveGiftCount(String rawCount) {
        if (!rawCount.matches(DIGITS_ONLY_REGEX)) {
            return Optional.empty();
        }
        try {
            int count = Integer.parseInt(rawCount);
            return count > 0 ? Optional.of(count) : Optional.empty();
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }
}
