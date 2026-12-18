package fr.traineau;

import java.util.List;

/**
 * CLI entry point: reads the CSV file and prints the night delivery report.
 */
public final class Main {

    public static void main(String[] args) {
        String inputFilePath = args.length > 0 ? args[0] : "livraisons.csv";
        List<String> csvLines = CsvParser.readLines(inputFilePath);
        System.out.println(NightReport.generateReport(csvLines));
    }
}
