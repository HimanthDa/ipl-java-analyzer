package com.ipl.util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * A small, dependency-free CSV reader.
 *
 * <p>Why not just {@code line.split(",")}? Because the IPL files contain
 * quoted fields that themselves contain commas and double quotes, for
 * example the venue {@code "Rajiv Gandhi International Stadium, Uppal"} and
 * the fielders list {@code "[""JH Kallis""]"}. A naive split would break
 * those rows into the wrong number of columns. This parser follows the
 * RFC 4180 rules:</p>
 *
 * <ul>
 *   <li>A field may be wrapped in double quotes.</li>
 *   <li>Inside a quoted field, two double quotes ({@code ""}) mean one
 *       literal double-quote character.</li>
 *   <li>Commas and line breaks inside a quoted field are part of the
 *       field, not separators.</li>
 *   <li>Empty fields become empty strings.</li>
 * </ul>
 */
public final class CsvReader {

    private CsvReader() {
        // Utility class - no instances.
    }

    /**
     * Reads a whole CSV file. The first row is the header row.
     *
     * @param path path to the CSV file
     * @return a list of rows, where each row is an array of field values
     * @throws IOException if the file cannot be read
     */
    public static List<String[]> read(Path path) throws IOException {
        String text = Files.readString(path, StandardCharsets.UTF_8);
        return parse(text);
    }

    /**
     * Parses CSV text into rows. Kept separate from {@link #read(Path)} so
     * the parsing logic can be tested without touching the file system.
     */
    static List<String[]> parse(String text) {
        List<String[]> rows = new ArrayList<>();
        List<String> currentRow = new ArrayList<>();
        StringBuilder currentField = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);

            if (inQuotes) {
                if (c == '"') {
                    // A doubled quote inside a quoted field is an escaped quote.
                    if (i + 1 < text.length() && text.charAt(i + 1) == '"') {
                        currentField.append('"');
                        i++; // skip the second quote
                    } else {
                        inQuotes = false; // closing quote
                    }
                } else {
                    currentField.append(c);
                }
            } else if (c == '"') {
                // An opening quote is only special at the start of a field.
                if (currentField.length() == 0) {
                    inQuotes = true;
                } else {
                    currentField.append(c);
                }
            } else if (c == ',') {
                currentRow.add(currentField.toString());
                currentField.setLength(0);
            } else if (c == '\r') {
                // Ignore carriage returns; '\n' ends the row.
            } else if (c == '\n') {
                currentRow.add(currentField.toString());
                currentField.setLength(0);
                rows.add(currentRow.toArray(new String[0]));
                currentRow = new ArrayList<>();
            } else {
                currentField.append(c);
            }
        }

        // Last row may not end with a newline.
        if (currentField.length() > 0 || !currentRow.isEmpty()) {
            currentRow.add(currentField.toString());
            rows.add(currentRow.toArray(new String[0]));
        }

        return rows;
    }
}
