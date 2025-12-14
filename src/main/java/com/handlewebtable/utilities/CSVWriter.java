package com.handlewebtable.utilities;

import java.io.FileWriter;
import java.nio.charset.StandardCharsets;
import java.util.Hashtable;
import java.util.List;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;

public class CSVWriter {

    public static void write(String filePath, List<String> columns, List<Hashtable<String, String>> rows) {
        try (FileWriter writer = new FileWriter(filePath, StandardCharsets.UTF_8);
             CSVPrinter csvPrinter = new CSVPrinter(writer, CSVFormat.DEFAULT.withHeader(columns.toArray(new String[0])))) {

            for (Hashtable<String, String> row : rows) {
                Object[] values = columns.stream().map(col -> row.getOrDefault(col, "")).toArray();
                csvPrinter.printRecord(values);
            }
            csvPrinter.flush();
        } catch (Exception e) {
            throw new RuntimeException("Failed to write CSV", e);
        }
    }
}
