package fr.traineau;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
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
        List<LigneParsee> resultats = new ArrayList<>();
        for (int i = 1; i < lignes.size(); i++) {
            String ligne = lignes.get(i);
            if (!ligne.isBlank()) {
                resultats.add(parserUneLigne(i + 1, ligne));
            }
        }
        return List.copyOf(resultats);
    }

    private static LigneParsee parserUneLigne(int numeroLigne, String ligne) {
        String[] champs = ligne.split(";", -1);
        if (champs.length != 4) {
            return new LigneParsee(Optional.empty(), Optional.of(new Erreur(numeroLigne, "format")));
        }

        Optional<Instant> utc = parserHorodatage(champs[0]);
        if (utc.isEmpty()) {
            return new LigneParsee(Optional.empty(), Optional.of(new Erreur(numeroLigne, "horodatage")));
        }

        String code = champs[1];
        if (!code.matches("SLD-\\d{4}-[A-Z]")) {
            return new LigneParsee(Optional.empty(), Optional.of(new Erreur(numeroLigne, "code")));
        }

        Optional<Integer> cadeaux = parserCadeaux(champs[3]);
        if (cadeaux.isEmpty()) {
            return new LigneParsee(Optional.empty(), Optional.of(new Erreur(numeroLigne, "cadeaux")));
        }

        Livraison livraison = new Livraison(numeroLigne, utc.get(), code, champs[2], cadeaux.get());
        return new LigneParsee(Optional.of(livraison), Optional.empty());
    }

    private static Optional<Instant> parserHorodatage(String texte) {
        if (!texte.matches("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}(Z|[+-]\\d{2}:\\d{2})")) {
            return Optional.empty();
        }
        try {
            return Optional.of(OffsetDateTime.parse(texte).toInstant());
        } catch (DateTimeParseException e) {
            return Optional.empty();
        }
    }

    private static Optional<Integer> parserCadeaux(String texte) {
        if (!texte.matches("\\d+")) {
            return Optional.empty();
        }
        try {
            int valeur = Integer.parseInt(texte);
            return valeur > 0 ? Optional.of(valeur) : Optional.empty();
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }
}
