package fr.traineau;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class JournalDuTraineauTest {

    @Test
    @DisplayName("Lit les lignes du fichier livraisons-exemple.csv")
    void lire_fichier() {
        List<String> lignes = CsvParser.lireFichier("livraisons-exemple.csv");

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

        List<LigneParsee> resultats = CsvParser.parserLignes(lignes);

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

    @Test
    @DisplayName("Point 1 : livraisons de la nuit (nb, 5 premières et 5 dernières en UTC)")
    void point1_livraisons_de_la_nuit() {
        List<Livraison> dansFenetre = List.of(
                new Livraison(2, Instant.parse("2026-12-25T00:00:00Z"), "SLD-0001-A", "B", 1),
                new Livraison(3, Instant.parse("2026-12-24T19:00:00Z"), "SLD-0002-A", "A", 1),
                new Livraison(4, Instant.parse("2026-12-25T00:00:00Z"), "SLD-0003-A", "C", 1),
                new Livraison(5, Instant.parse("2026-12-25T01:00:00Z"), "SLD-0004-A", "D", 1),
                new Livraison(6, Instant.parse("2026-12-25T02:00:00Z"), "SLD-0005-A", "E", 1),
                new Livraison(7, Instant.parse("2026-12-25T03:00:00Z"), "SLD-0006-A", "F", 1)
        );

        String section = Rapport.livraisonsDeLaNuit(dansFenetre);

        assertThat(section).isEqualTo("""
                1. Livraisons de la nuit : 6
                  5 premières :
                  - ligne 3 | 2026-12-24T19:00:00Z | SLD-0002-A | A | 1
                  - ligne 2 | 2026-12-25T00:00:00Z | SLD-0001-A | B | 1
                  - ligne 4 | 2026-12-25T00:00:00Z | SLD-0003-A | C | 1
                  - ligne 5 | 2026-12-25T01:00:00Z | SLD-0004-A | D | 1
                  - ligne 6 | 2026-12-25T02:00:00Z | SLD-0005-A | E | 1
                  5 dernières :
                  - ligne 2 | 2026-12-25T00:00:00Z | SLD-0001-A | B | 1
                  - ligne 4 | 2026-12-25T00:00:00Z | SLD-0003-A | C | 1
                  - ligne 5 | 2026-12-25T01:00:00Z | SLD-0004-A | D | 1
                  - ligne 6 | 2026-12-25T02:00:00Z | SLD-0005-A | E | 1
                  - ligne 7 | 2026-12-25T03:00:00Z | SLD-0006-A | F | 1""");
    }
}
