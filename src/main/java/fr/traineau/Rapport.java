package fr.traineau;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.joining;
import static java.util.stream.Collectors.summingInt;

public final class Rapport {

    private Rapport() {}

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
        return "";
    }
}
