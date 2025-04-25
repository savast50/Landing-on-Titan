package project1_2.Physics;

import java.io.*;
import java.util.*;

public class CSVwriter {
    public void write(ArrayList<Double>[] data, String fileName, ArrayList<String> names) {
        String delimiter = ",";  // or ";" if you really want semicolons
        String[] columns = { "x", "y", "z", "v_x", "v_y", "v_z" };

        try (PrintWriter pw = new PrintWriter(new FileWriter(fileName))) {
            // 1) Build the header row
            StringBuilder header = new StringBuilder("Time");
            for (String name : names) {
                for (String col : columns) {
                    header.append(delimiter)
                            .append(name).append("_").append(col);
                }
            }
            pw.println(header);

            // 2) Write each time‐step as one line
            int steps = data[0].size();          // how many rows of data
            int fields = data.length;            // 1 + names.size()*6
            for (int i = 0; i < steps; i++) {
                StringBuilder row = new StringBuilder();
                row.append(data[0].get(i));       // time value

                // then each of the other fields
                for (int j = 1; j < fields; j++) {
                    row.append(delimiter)
                            .append(data[j].get(i));
                }
                pw.println(row);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
