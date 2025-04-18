package project1_2.Physics;
import java.io.*;
import java.util.*;

public class CSVwriter {
    public static void main(String[] args) {
        
    }
    public void write(ArrayList<Double>[] data, String FileName, ArrayList<String> names){
        String[] info = {"x","y","z","v_x","v_y","v_z"};
        try(FileWriter file = new FileWriter(FileName)){
            for(int i = 0; i<data.length; i++){
                StringBuffer l = new StringBuffer();
                if (i == 0) {
                    l.append("Time"); 
                } else {
                    l.append(names.get((i-1)/6));
                    l.append(" ");
                    l.append(info[(i-1)%6]);
                }
                l.append(";");

                for(int j = 0; j<data[0].size(); j++){
                    l.append(data[i].get(j));
                    l.append(";");
                }
                file.write(l.toString() + "\n");
            }
        }
        catch(Exception e){
            e.printStackTrace();
        }
    }
}
