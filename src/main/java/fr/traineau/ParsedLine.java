package fr.traineau;

import java.util.Optional;

/**
 * Outcome of parsing a single CSV line: either a valid {@link Delivery} or a {@link ParseError}.
 */
public record ParsedLine(Optional<Delivery> delivery, Optional<ParseError> error) {

    public static ParsedLine valid(Delivery delivery) {
        return new ParsedLine(Optional.of(delivery), Optional.empty());
    }

    public static ParsedLine invalid(int lineNumber, String reason) {
        return new ParsedLine(Optional.empty(), Optional.of(new ParseError(lineNumber, reason)));
    }
}
