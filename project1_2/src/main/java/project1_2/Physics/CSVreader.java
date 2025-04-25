package project1_2.Physics;

import java.io.*;
import java.util.*;

public class CSVreader {
    public final List<String> headers = new ArrayList<>();
    public final List<double[]> rows = new ArrayList<>();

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

    public List<String> getHeaders() {
        return Collections.unmodifiableList(headers);
    }

    public List<double[]> getRows() {
        return Collections.unmodifiableList(rows);
    }
}
