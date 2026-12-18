package fr.traineau;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class JournalDuTraineauTest {

    @Test
    @DisplayName("Lit les lignes du fichier livraisons-exemple.csv")
    void lire_fichier() {
        List<String> lignes = JournalDuTraineau.lireFichier("livraisons-exemple.csv");

        assertThat(lignes).hasSize(17);
        assertThat(lignes.getFirst()).isEqualTo("horodatage;code;ville;cadeaux");
    }
}
