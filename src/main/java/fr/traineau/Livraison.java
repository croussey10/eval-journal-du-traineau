package fr.traineau;

import java.time.Instant;

public record Livraison(int ligne, Instant utc, String code, String ville, int cadeaux) {}
