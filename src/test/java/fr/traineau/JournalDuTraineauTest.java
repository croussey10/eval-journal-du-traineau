package fr.traineau;

import fr.traineau.JournalDuTraineau.Erreur;
import fr.traineau.JournalDuTraineau.LigneParsee;
import fr.traineau.JournalDuTraineau.Livraison;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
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

    @Test
    @DisplayName("Parse les lignes valides et détecte les erreurs dans l'ordre R5")
    void parser_lignes() {
        List<String> lignes = List.of(
                "horodatage;code;ville;cadeaux",
                "2026-12-24T23:30:00+01:00;SLD-0042-A;Dijon;12",
                "",
                "2026-12-24T20:00:00+01:00;SLD-0101-F;Nice",
                "2026-12-24T25:00:00+01:00;SLD-0101-F;Nice;1",
                "2026-12-24T22:00:00+01:00;sld-0042-a;Dijon;2",
                "2026-12-24T20:00:00+01:00;SLD-0101-F;Nice;-2",
                "2026-02-30T12:00:00Z;mauvais;Nice;-2"
        );

        List<LigneParsee> resultats = JournalDuTraineau.parserLignes(lignes);

        assertThat(resultats).hasSize(6);
        assertThat(resultats.get(0).livraison()).contains(
                new Livraison(2, Instant.parse("2026-12-24T22:30:00Z"), "SLD-0042-A", "Dijon", 12)
        );
        assertThat(resultats.get(1).erreur()).contains(new Erreur(4, "format"));
        assertThat(resultats.get(2).erreur()).contains(new Erreur(5, "horodatage"));
        assertThat(resultats.get(3).erreur()).contains(new Erreur(6, "code"));
        assertThat(resultats.get(4).erreur()).contains(new Erreur(7, "cadeaux"));
        assertThat(resultats.get(5).erreur()).contains(new Erreur(8, "horodatage"));
    }
}
