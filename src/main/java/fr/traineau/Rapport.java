package fr.traineau;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.counting;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.joining;
import static java.util.stream.Collectors.summingInt;

public final class Rapport {

    private static final Instant DEBUT_FENETRE = Instant.parse("2026-12-24T18:00:00Z");
    private static final Instant FIN_FENETRE = Instant.parse("2026-12-25T06:00:00Z");
    private static final List<String> RAISONS_ERREUR = List.of("format", "horodatage", "code", "cadeaux");

    private Rapport() {}

    public static boolean estDansFenetre(Livraison d) {
        return !d.utc().isBefore(DEBUT_FENETRE) && d.utc().isBefore(FIN_FENETRE);
    }

    public static String livraisonsDeLaNuit(List<Livraison> dansFenetre) {
        List<Livraison> triees = dansFenetre.stream()
                .sorted(Comparator.comparing(Livraison::utc).thenComparingInt(Livraison::ligne))
                .toList();

        String premieres = triees.stream()
                .limit(5)
                .map(Rapport::formaterLivraison)
                .collect(joining("\n"));

        String dernieres = triees.stream()
                .skip(Math.max(0, triees.size() - 5))
                .map(Rapport::formaterLivraison)
                .collect(joining("\n"));

        return "1. Livraisons de la nuit : " + triees.size()
                + "\n  5 premières :\n" + premieres
                + "\n  5 dernières :\n" + dernieres;
    }

    private static String formaterLivraison(Livraison d) {
        return "  - ligne " + d.ligne() + " | " + d.utc() + " | " + d.code() + " | " + d.ville() + " | " + d.cadeaux();
    }

    public static String top10Villes(List<Livraison> dansFenetre) {
        String top10 = dansFenetre.stream()
                .collect(groupingBy(Livraison::ville, summingInt(Livraison::cadeaux)))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(10)
                .map(e -> "  - " + e.getKey() + " : " + e.getValue())
                .collect(joining("\n"));

        return "2. Top 10 des villes :\n" + top10;
    }

    public static String totalCadeaux(List<Livraison> dansFenetre) {
        int total = dansFenetre.stream()
                .mapToInt(Livraison::cadeaux)
                .sum();
        return "3. Total de cadeaux livrés : " + total;
    }

    public static String horsFenetre(List<Livraison> valides) {
        List<Livraison> hors = valides.stream()
                .filter(d -> !estDansFenetre(d))
                .toList();

        long enAvance = hors.stream()
                .filter(d -> d.utc().isBefore(DEBUT_FENETRE))
                .count();
        long enRetard = hors.size() - enAvance;

        String premieres = hors.stream()
                .limit(5)
                .map(d -> "  - ligne " + d.ligne()
                        + " | " + d.ville()
                        + " | " + (d.utc().isBefore(DEBUT_FENETRE) ? "avance" : "retard"))
                .collect(joining("\n"));

        return "4. Hors fenêtre : " + enAvance + " en avance, " + enRetard + " en retard\n" + premieres;
    }

    public static String erreurs(List<Erreur> erreurs) {
        Map<String, Long> comptes = erreurs.stream()
                .collect(groupingBy(Erreur::raison, counting()));

        String parRaison = RAISONS_ERREUR.stream()
                .map(r -> "  - " + r + " : " + comptes.getOrDefault(r, 0L))
                .collect(joining("\n"));

        String premieres = erreurs.stream()
                .limit(5)
                .map(e -> "  - ligne " + e.ligne() + " | " + e.raison())
                .collect(joining("\n"));

        return "5. Erreurs :\n" + parRaison + "\n  5 premières :\n" + premieres;
    }

    public static String genererRapport(List<String> lignes) {
        List<LigneParsee> parsees = CsvParser.parserLignes(lignes);

        List<Livraison> valides = parsees.stream()
                .flatMap(l -> l.livraison().stream())
                .toList();

        List<Livraison> dansFenetre = valides.stream()
                .filter(Rapport::estDansFenetre)
                .toList();

        List<Erreur> listeErreurs = parsees.stream()
                .flatMap(l -> l.erreur().stream())
                .toList();

        return String.join("\n\n",
                livraisonsDeLaNuit(dansFenetre),
                top10Villes(dansFenetre),
                totalCadeaux(dansFenetre),
                horsFenetre(valides),
                erreurs(listeErreurs)
        );
    }
}
