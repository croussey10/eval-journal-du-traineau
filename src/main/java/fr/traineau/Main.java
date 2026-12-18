package fr.traineau;

import java.util.List;

public final class Main {

    public static void main(String[] args) {
        String fichier = args.length > 0 ? args[0] : "livraisons.csv";
        List<String> lignes = CsvParser.lireFichier(fichier);
        System.out.println(Rapport.genererRapport(lignes));
    }
}
