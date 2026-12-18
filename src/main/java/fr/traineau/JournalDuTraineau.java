package fr.traineau;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class JournalDuTraineau {

    public static List<String> lireFichier(String chemin) {
        try {
            return Files.readAllLines(Path.of(chemin), StandardCharsets.UTF_8);
        } catch (IOException e) {
            return List.of();
        }
    }
}
