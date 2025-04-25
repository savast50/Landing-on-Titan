package project1_2.Physics;

import java.io.*;
import java.util.*;

public class ICReader {
    private ArrayList<String> names = new ArrayList<>();
    private ArrayList<ArrayList<Double>> coord = new ArrayList<>();
    private ArrayList<ArrayList<Double>> spd   = new ArrayList<>();
    private ArrayList<Double> mass = new ArrayList<>();

    public void parser(String fileName) {
        double au = 1;
        List<List<String>> records = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = br.readLine()) != null) {
                records.add(Arrays.asList(line.split(";")));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        int endIndex = records.size();
        for (int i = 1; i < records.size(); i++) {
            if (records.get(i).isEmpty()) {
                endIndex = i;
                break;
            }
        }

        for (int i = 1; i < endIndex; i++) {
            List<String> row = records.get(i);
            names.add(row.get(0));
            mass.add(Double.parseDouble(row.get(7).replace(",", ".")));

            ArrayList<Double> position = new ArrayList<>();
            for (int j = 1; j <= 3; j++) {
                position.add(Double.parseDouble(row.get(j).replace(",", ".")) / au);
            }
            coord.add(position);

            ArrayList<Double> speed = new ArrayList<>();
            for (int j = 4; j <= 6; j++) {
                speed.add(Double.parseDouble(row.get(j).replace(",", ".")) / au);
            }
            spd.add(speed);
        }
    }

    public ArrayList<String> getName() {
        return names;
    }

    public ArrayList<ArrayList<Double>> getCoord() {
        return coord;
    }

    public ArrayList<ArrayList<Double>> getspeed() {
        return spd;
    }

    public ArrayList<Double> getmass() {
        return mass;
    }
}


