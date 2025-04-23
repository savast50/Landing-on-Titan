package project1_2.Physics;
import java.io.*;
import java.util.*;

public class CSVreader {
    private ArrayList<String> names = new ArrayList<>();
    private ArrayList<ArrayList<Double>> coord = new ArrayList<>();
    private ArrayList<ArrayList<Double>> spd = new ArrayList<>();
    private ArrayList<Double> mass = new ArrayList<>();

    public static void main(String[] args) {
        String FileName = "project1_2\\src\\main\\java\\project1_2\\Physics\\IC.csv";
        CSVreader file = new CSVreader();
        file.parser(FileName);
    }
    public void parser(String FileName){
        //double au = 149597870.7;
        double au = 1;
        List<List<String>> records = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(FileName))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] values = line.split(";");
                records.add(Arrays.asList(values));
            }
        }
        catch(Exception e) {
            e.printStackTrace();
        }
        int index = 0;
        for(int i = 1; i<records.size(); i++){
            if (records.get(i).size() == 0) {
                index = i;
                break;
            }
        }
        for(int i = 1; i<index; i++){
            List<String> tmp = records.get(i);
            names.add(tmp.get(0));
            mass.add(Double.parseDouble(tmp.get(7).replace(",", ".")));

            ArrayList<Double> position = new ArrayList<>();
            for(int j = 1; j<4;j++)
                position.add((Double.parseDouble(tmp.get(j).replace(",", ".")))/au);

            coord.add(position);

            ArrayList<Double> speed = new ArrayList<>();
            for(int j = 4; j<7;j++)
                speed.add((Double.parseDouble(tmp.get(j).replace(",", ".")))/au);

            spd.add(speed);
                  
        }
    }
    public ArrayList<String> getName(){
        return this.names;
      }
    public ArrayList<ArrayList<Double>> getCoord(){
        return this.coord;
      }
    public ArrayList<ArrayList<Double>> getspeed(){
        return this.spd;
      }
    public ArrayList<Double> getmass(){
        return this.mass;
      }

}