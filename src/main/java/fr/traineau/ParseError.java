package fr.traineau;

/**
 * Validation failure on a specific CSV line, recording the first failing rule (R5).
 */
public record ParseError(int lineNumber, String reason) {}
