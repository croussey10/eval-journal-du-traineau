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

    @Test
    @DisplayName("Point 2 : top 10 des villes (décroissant puis alphabétique)")
    void point2_top_10_villes() {
        Instant t = Instant.parse("2026-12-24T20:00:00Z");
        List<Livraison> dansFenetre = List.of(
                new Livraison(2, t, "SLD-0001-A", "Lyon", 5),
                new Livraison(3, t, "SLD-0001-A", "Lyon", 5),
                new Livraison(4, t, "SLD-0001-A", "Dijon", 10),
                new Livraison(5, t, "SLD-0001-A", "Paris", 20),
                new Livraison(6, t, "SLD-0001-A", "V1", 9),
                new Livraison(7, t, "SLD-0001-A", "V2", 8),
                new Livraison(8, t, "SLD-0001-A", "V3", 7),
                new Livraison(9, t, "SLD-0001-A", "V4", 6),
                new Livraison(10, t, "SLD-0001-A", "V5", 5),
                new Livraison(11, t, "SLD-0001-A", "V6", 4),
                new Livraison(12, t, "SLD-0001-A", "V7", 3),
                new Livraison(13, t, "SLD-0001-A", "V8", 2),
                new Livraison(14, t, "SLD-0001-A", "Exclue", 1)
        );

        String section = Rapport.top10Villes(dansFenetre);

        assertThat(section).isEqualTo("""
                2. Top 10 des villes :
                  - Paris : 20
                  - Dijon : 10
                  - Lyon : 10
                  - V1 : 9
                  - V2 : 8
                  - V3 : 7
                  - V4 : 6
                  - V5 : 5
                  - V6 : 4
                  - V7 : 3""");
    }

    @Test
    @DisplayName("Point 3 : total de cadeaux livrés dans la fenêtre")
    void point3_total_cadeaux() {
        Instant t = Instant.parse("2026-12-24T20:00:00Z");
        List<Livraison> dansFenetre = List.of(
                new Livraison(2, t, "SLD-0001-A", "Dijon", 12),
                new Livraison(3, t, "SLD-0002-B", "Paris", 20)
        );

        assertThat(Rapport.totalCadeaux(dansFenetre))
                .isEqualTo("3. Total de cadeaux livrés : 32");
    }

    @Test
    @DisplayName("Point 4 : hors fenêtre (18:00Z inclus / 06:00Z exclu, avance et retard)")
    void point4_hors_fenetre() {
        List<Livraison> valides = List.of(
                new Livraison(2, Instant.parse("2026-12-24T17:59:59Z"), "SLD-0001-A", "Lille", 1),
                new Livraison(3, Instant.parse("2026-12-24T18:00:00Z"), "SLD-0002-A", "InclusDebut", 1),
                new Livraison(4, Instant.parse("2026-12-25T05:59:59Z"), "SLD-0003-A", "InclusFin", 1),
                new Livraison(5, Instant.parse("2026-12-25T06:00:00Z"), "SLD-0004-A", "Paris", 1)
        );

        String section = Rapport.horsFenetre(valides);

        assertThat(section).isEqualTo("""
                4. Hors fenêtre : 1 en avance, 1 en retard
                  - ligne 2 | Lille | avance
                  - ligne 5 | Paris | retard""");
    }

    @Test
    @DisplayName("Point 5 : nombre d'erreurs par raison et 5 premières")
    void point5_erreurs() {
        List<Erreur> erreurs = List.of(
                new Erreur(2, "code"),
                new Erreur(3, "code"),
                new Erreur(4, "horodatage"),
                new Erreur(5, "format"),
                new Erreur(6, "cadeaux"),
                new Erreur(7, "format")
        );

        String section = Rapport.erreurs(erreurs);

        assertThat(section).isEqualTo("""
                5. Erreurs :
                  - format : 2
                  - horodatage : 1
                  - code : 2
                  - cadeaux : 1
                  5 premières :
                  - ligne 2 | code
                  - ligne 3 | code
                  - ligne 4 | horodatage
                  - ligne 5 | format
                  - ligne 6 | cadeaux""");
    }

    @Test
    @DisplayName("Rapport complet sur livraisons-exemple.csv")
    void rapport_complet_sur_exemple() {
        List<String> lignes = CsvParser.lireFichier("livraisons-exemple.csv");

        String rapport = Rapport.genererRapport(lignes);

        assertThat(rapport).isEqualTo("""
                1. Livraisons de la nuit : 7
                  5 premières :
                  - ligne 17 | 2026-12-24T18:00:00Z | SLD-0001-Z | Lille | 8
                  - ligne 5 | 2026-12-24T18:30:00Z | SLD-0042-A | Paris | 20
                  - ligne 2 | 2026-12-24T22:30:00Z | SLD-0042-A | Dijon | 12
                  - ligne 15 | 2026-12-24T22:59:00Z | SLD-0042-A | Lyon | 7
                  - ligne 4 | 2026-12-25T00:00:00Z | SLD-0007-C | Montréal | 8
                  5 dernières :
                  - ligne 2 | 2026-12-24T22:30:00Z | SLD-0042-A | Dijon | 12
                  - ligne 15 | 2026-12-24T22:59:00Z | SLD-0042-A | Lyon | 7
                  - ligne 4 | 2026-12-25T00:00:00Z | SLD-0007-C | Montréal | 8
                  - ligne 14 | 2026-12-25T00:00:00Z | SLD-0777-G | Tokyo | 15
                  - ligne 7 | 2026-12-25T05:00:00Z | SLD-2024-E | Dijon | 4

                2. Top 10 des villes :
                  - Paris : 20
                  - Dijon : 16
                  - Tokyo : 15
                  - Lille : 8
                  - Montréal : 8
                  - Lyon : 7

                3. Total de cadeaux livrés : 74

                4. Hors fenêtre : 1 en avance, 2 en retard
                  - ligne 3 | Lyon | retard
                  - ligne 6 | Lille | avance
                  - ligne 16 | Paris | retard

                5. Erreurs :
                  - format : 1
                  - horodatage : 1
                  - code : 2
                  - cadeaux : 1
                  5 premières :
                  - ligne 8 | code
                  - ligne 10 | code
                  - ligne 11 | horodatage
                  - ligne 12 | format
                  - ligne 13 | cadeaux""");
    }
}
