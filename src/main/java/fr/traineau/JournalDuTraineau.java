package fr.traineau;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public final class JournalDuTraineau {

    public record Livraison(int ligne, Instant utc, String code, String ville, int cadeaux) {}
    public record Erreur(int ligne, String raison) {}
    public record LigneParsee(Optional<Livraison> livraison, Optional<Erreur> erreur) {}

    public static List<String> lireFichier(String chemin) {
        try {
            return Files.readAllLines(Path.of(chemin), StandardCharsets.UTF_8);
        } catch (IOException e) {
            return List.of();
        }
    }

    public static List<LigneParsee> parserLignes(List<String> lignes) {
        return List.of();
    }
}
