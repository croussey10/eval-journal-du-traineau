package fr.traineau;

import java.util.Comparator;
import java.util.List;

import static java.util.stream.Collectors.joining;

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
        return "";
    }
}
