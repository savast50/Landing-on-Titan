package project1_2.Physics;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * A utility class for reading data from CSV (Comma Separated Values) files.
 * It provides methods for parsing multi-column data and specific two-column data.
 */
public class CSVreader {

    public final List<String> headers = new ArrayList<>();

    public final List<double[]> rows = new ArrayList<>();

    /**
     * Parses a multi-column CSV file, storing its headers and rows internally.
     *
     * @param path The path to the CSV file.
     * @throws IOException If there is an error reading the CSV file or the format is inconsistent.
     */
    public void parse(String path) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line = br.readLine();
            if (line == null) throw new IOException("CSV file is empty: " + path);

            String[] headParts = line.split(",", -1);
            headers.clear();
            headers.addAll(Arrays.asList(headParts));

            rows.clear();
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",", -1);
                if (parts.length != headers.size())
                    throw new IOException("Row has " + parts.length + " columns but header has " + headers.size() + ": " + line);
                double[] vals = new double[parts.length];
                for (int i = 0; i < parts.length; i++) {
                    vals[i] = Double.parseDouble(parts[i]);
                }
                rows.add(vals);
            }
        }
    }

    /**
     * Returns an unmodifiable list of the headers parsed from the CSV file.
     * @return A List of header strings.
     */
    public List<String> getHeaders() {
        return Collections.unmodifiableList(headers);
    }

    /**
     * Returns an unmodifiable list of the data rows parsed from the CSV file.
     * Each row is represented as a double array.
     * @return A List of double arrays, each representing a row of data.
     */
    public List<double[]> getRows() {
        return Collections.unmodifiableList(rows);
    }

    /**
     * Parses a CSV file expected to have exactly two columns: "Time" and specified data column.
     * Designed for simple x,y data plotting, such as wind functions.
     *
     * @param path The path to the CSV file.
     * @param dataColumnName The expected name of second data column.
     * @return A List of double arrays, where each array contains [xValue, yValue].
     * @throws IOException If there is an error reading the CSV file or the format is incorrect.
     */
    public List<double[]> windRead(String path, String dataColumnName) throws IOException {
        List<double[]> result = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line = br.readLine();
            if (line == null) throw new IOException("CSV file is empty: " + path);

            // Check header
            String[] headParts = line.split(",", -1);
            if (headParts.length != 2 || !headParts[0].trim().equals("Time") || !headParts[1].trim().equals(dataColumnName)) {
                throw new IOException("Unexpected CSV header format for windRead: " + line);
            }

            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",", -1);
                if (parts.length != 2) {
                    throw new IOException("Row has " + parts.length + " columns but expected 2: " + line);
                }
                double xVal = Double.parseDouble(parts[0]);
                double yVal = Double.parseDouble(parts[1]);
                result.add(new double[]{xVal, yVal});
            }
        }
        return result;
    }
}
