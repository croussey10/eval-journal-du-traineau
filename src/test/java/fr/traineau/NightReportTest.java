package fr.traineau;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class NightReportTest {

    @Test
    @DisplayName("Reads lines from livraisons-exemple.csv")
    void read_example_csv_lines() {
        List<String> lines = CsvParser.readLines("livraisons-exemple.csv");

        assertThat(lines).hasSize(17);
        assertThat(lines.getFirst()).isEqualTo("horodatage;code;ville;cadeaux");
    }

    @Test
    @DisplayName("Parses valid lines and detects errors in R5 priority order")
    void parse_valid_and_invalid_lines() {
        List<String> lines = List.of(
                "horodatage;code;ville;cadeaux",
                "2026-12-24T23:30:00+01:00;SLD-0042-A;Dijon;12",
                "",
                "2026-12-24T20:00:00+01:00;SLD-0101-F;Nice",
                "2026-12-24T25:00:00+01:00;SLD-0101-F;Nice;1",
                "2026-12-24T22:00:00+01:00;sld-0042-a;Dijon;2",
                "2026-12-24T20:00:00+01:00;SLD-0101-F;Nice;-2",
                "2026-02-30T12:00:00Z;invalid;Nice;-2"
        );

        List<ParsedLine> parsed = CsvParser.parseLines(lines);

        assertThat(parsed).hasSize(6);
        assertThat(parsed.get(0).delivery()).contains(
                new Delivery(2, Instant.parse("2026-12-24T22:30:00Z"), "SLD-0042-A", "Dijon", 12)
        );
        assertThat(parsed.get(1).error()).contains(new ParseError(4, "format"));
        assertThat(parsed.get(2).error()).contains(new ParseError(5, "horodatage"));
        assertThat(parsed.get(3).error()).contains(new ParseError(6, "code"));
        assertThat(parsed.get(4).error()).contains(new ParseError(7, "cadeaux"));
        assertThat(parsed.get(5).error()).contains(new ParseError(8, "horodatage"));
    }

    @Test
    @DisplayName("Point 1: night deliveries count, first 5 and last 5 in UTC order")
    void point1_night_deliveries() {
        List<Delivery> inWindow = List.of(
                new Delivery(2, Instant.parse("2026-12-25T00:00:00Z"), "SLD-0001-A", "B", 1),
                new Delivery(3, Instant.parse("2026-12-24T19:00:00Z"), "SLD-0002-A", "A", 1),
                new Delivery(4, Instant.parse("2026-12-25T00:00:00Z"), "SLD-0003-A", "C", 1),
                new Delivery(5, Instant.parse("2026-12-25T01:00:00Z"), "SLD-0004-A", "D", 1),
                new Delivery(6, Instant.parse("2026-12-25T02:00:00Z"), "SLD-0005-A", "E", 1),
                new Delivery(7, Instant.parse("2026-12-25T03:00:00Z"), "SLD-0006-A", "F", 1)
        );

        String section = NightReport.formatNightDeliveries(inWindow);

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
    @DisplayName("Point 2: top 10 cities by gift total (descending, then alphabetical)")
    void point2_top_ten_cities() {
        Instant timestamp = Instant.parse("2026-12-24T20:00:00Z");
        List<Delivery> inWindow = List.of(
                new Delivery(2, timestamp, "SLD-0001-A", "Lyon", 5),
                new Delivery(3, timestamp, "SLD-0001-A", "Lyon", 5),
                new Delivery(4, timestamp, "SLD-0001-A", "Dijon", 10),
                new Delivery(5, timestamp, "SLD-0001-A", "Paris", 20),
                new Delivery(6, timestamp, "SLD-0001-A", "V1", 9),
                new Delivery(7, timestamp, "SLD-0001-A", "V2", 8),
                new Delivery(8, timestamp, "SLD-0001-A", "V3", 7),
                new Delivery(9, timestamp, "SLD-0001-A", "V4", 6),
                new Delivery(10, timestamp, "SLD-0001-A", "V5", 5),
                new Delivery(11, timestamp, "SLD-0001-A", "V6", 4),
                new Delivery(12, timestamp, "SLD-0001-A", "V7", 3),
                new Delivery(13, timestamp, "SLD-0001-A", "V8", 2),
                new Delivery(14, timestamp, "SLD-0001-A", "Exclue", 1)
        );

        String section = NightReport.formatTopTenCities(inWindow);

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
    @DisplayName("Point 3: total gifts delivered within the window")
    void point3_total_gifts() {
        Instant timestamp = Instant.parse("2026-12-24T20:00:00Z");
        List<Delivery> inWindow = List.of(
                new Delivery(2, timestamp, "SLD-0001-A", "Dijon", 12),
                new Delivery(3, timestamp, "SLD-0002-B", "Paris", 20)
        );

        assertThat(NightReport.formatTotalGifts(inWindow))
                .isEqualTo("3. Total de cadeaux livrés : 32");
    }

    @Test
    @DisplayName("Point 4: out-of-window deliveries (18:00Z inclusive, 06:00Z exclusive)")
    void point4_out_of_window_deliveries() {
        List<Delivery> validDeliveries = List.of(
                new Delivery(2, Instant.parse("2026-12-24T17:59:59Z"), "SLD-0001-A", "Lille", 1),
                new Delivery(3, Instant.parse("2026-12-24T18:00:00Z"), "SLD-0002-A", "InclusDebut", 1),
                new Delivery(4, Instant.parse("2026-12-25T05:59:59Z"), "SLD-0003-A", "InclusFin", 1),
                new Delivery(5, Instant.parse("2026-12-25T06:00:00Z"), "SLD-0004-A", "Paris", 1)
        );

        String section = NightReport.formatOutOfWindowDeliveries(validDeliveries);

        assertThat(section).isEqualTo("""
                4. Hors fenêtre : 1 en avance, 1 en retard
                  - ligne 2 | Lille | avance
                  - ligne 5 | Paris | retard""");
    }

    @Test
    @DisplayName("Point 5: error counts by reason and first 5 errors")
    void point5_error_summary() {
        List<ParseError> errors = List.of(
                new ParseError(2, "code"),
                new ParseError(3, "code"),
                new ParseError(4, "horodatage"),
                new ParseError(5, "format"),
                new ParseError(6, "cadeaux"),
                new ParseError(7, "format")
        );

        String section = NightReport.formatErrors(errors);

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
    @DisplayName("Full report matches expected output on livraisons-exemple.csv")
    void full_report_on_example_csv() {
        List<String> lines = CsvParser.readLines("livraisons-exemple.csv");

        String report = NightReport.generateReport(lines);

        assertThat(report).isEqualTo("""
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
