package project1_2.Physics;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;

/**
 * A utility class for writing data to CSV (Comma Separated Values) files.
 * It provides methods for writing multi-column data and specific two-column data.
 */
public class CSVwriter {
    /**
     * Writes multi-dimensional data to a CSV file.
     * The first column is "Time", followed by columns named based on provided names and standard suffixes (x, y, z, v_x, v_y, v_z).
     *
     * @param data An array of ArrayLists, where data[0] is the "Time" column and subsequent ArrayLists are other data series.
     * @param fileName The path to the CSV file to write.
     * @param names An ArrayList of names used to generate column headers for data series other than "Time".
     */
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

    /**
     * Writes two columns of doubles to a CSV file.
     * The first column is named "Time", and the second column is named as specified.
     * This method is designed for simple x,y data plotting, such as wind functions.
     *
     * @param xData The data for the first column (e.g., time or altitude).
     * @param yData The data for the second column (e.g., wind speed or spline value).
     * @param fileName The path to the CSV file to write.
     * @param yColumnName The name for the second column's header.
     */
    public void windWrite(ArrayList<Double> xData, ArrayList<Double> yData, String fileName, String yColumnName) {
        String delimiter = ",";

        try (PrintWriter pw = new PrintWriter(new FileWriter(fileName))) {
            // Build the header row for two columns
            pw.println("Time" + delimiter + yColumnName);

            // Write each data point as one line
            int steps = xData.size();
            for (int i = 0; i < steps; i++) {
                StringBuilder row = new StringBuilder();
                row.append(xData.get(i));
                row.append(delimiter).append(yData.get(i));
                pw.println(row);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
