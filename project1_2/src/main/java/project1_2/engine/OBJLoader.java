package project1_2.engine;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.File;
import java.util.List;

import org.joml.Vector2f;
import org.joml.Vector3f;

import project1_2.engine.render.ModelData;

import java.util.ArrayList;

public class OBJLoader {
    public static ModelData loadOBJModel(String fileName, Loader loader){
        FileReader fr = null;
        try{
            fr = new FileReader(new File("res/"+fileName+".obj"));
        }
        catch (FileNotFoundException e) {
            System.err.println("Couldn't load file: " + fileName);
            e.printStackTrace();
            return null; // <- This is the important part
        }

        BufferedReader reader = new BufferedReader(fr);
        String line;
        List<Vector3f> vertices = new ArrayList<>();
        List<Vector2f> textures = new ArrayList<>();
        List<Vector3f> normals = new ArrayList<>();
        List<Integer> indices = new ArrayList<>();

        float[] verticesArr = null;
        float[] normalsArr = null;
        float[] texturesArr = null;
        int[] indicesArr = null;
        try{
            while(true){
                line = reader.readLine();
                String[] currentLine = line.split(" ");
                if (line.startsWith("v ")){
                    Vector3f vertex = new Vector3f(
                        Float.parseFloat(currentLine[1]),
                        Float.parseFloat(currentLine[2]), 
                        Float.parseFloat(currentLine[3])
                    );
                    vertices.add(vertex);
                }
                else if (line.startsWith("vt ")){
                    Vector2f texture = new Vector2f(
                        Float.parseFloat(currentLine[1]),
                        Float.parseFloat(currentLine[2]) 
                    );
                    textures.add(texture);
                }
                else if (line.startsWith("vn ")){
                    Vector3f normal = new Vector3f(
                        Float.parseFloat(currentLine[1]),
                        Float.parseFloat(currentLine[2]), 
                        Float.parseFloat(currentLine[3])
                    );
                    normals.add(normal);
                }
                else if (line.startsWith("f ")){
                    texturesArr = new float[vertices.size() * 2];
                    normalsArr = new float[vertices.size() * 3];
                    break;
                }
            }
            while(line != null){
                if (!line.startsWith("f ")){
                    line = reader.readLine();
                    continue;
                }
                String[] currentLine = line.split(" ");
                String[] vertex1 = currentLine[1].split("/");
                String[] vertex2 = currentLine[2].split("/");
                String[] vertex3 = currentLine[3].split("/");

                processVertex(vertex1, indices, textures, normals, texturesArr, normalsArr);
                processVertex(vertex2, indices, textures, normals, texturesArr, normalsArr);
                processVertex(vertex3, indices, textures, normals, texturesArr, normalsArr);

                line = reader.readLine();
            }
            reader.close();
        }
        catch (Exception e){
            e.printStackTrace();
        }
        verticesArr = new float[vertices.size() * 3];
        indicesArr = new int[indices.size()];
        int vertexPointer = 0;
        for (Vector3f vertex:vertices){
            verticesArr[vertexPointer * 3] = vertex.x;
            verticesArr[vertexPointer * 3 + 1] = vertex.y;
            verticesArr[vertexPointer * 3 + 2] = vertex.z;
            vertexPointer += 1;
        }
        for (int i = 0; i < indices.size(); i++){
            indicesArr[i] = indices.get(i);
        }
        return loader.loadtoVAO(verticesArr, texturesArr, indicesArr);
    }
    private static void processVertex(
        String[] vertexData, 
        List<Integer> indices,
        List<Vector2f> textures,
        List<Vector3f> normals,
        float[] textureArr,
        float[] normalsArr
    ){
        int currentVertexPointer = Integer.parseInt(vertexData[0]) - 1;
        indices.add(currentVertexPointer);
        Vector2f currentTex = textures.get(Integer.parseInt(vertexData[1]) - 1);
        textureArr[currentVertexPointer * 2] = currentTex.x;
        textureArr[currentVertexPointer * 2 + 1] = 1 - currentTex.y;
        Vector3f currentNorm = normals.get(Integer.parseInt(vertexData[2]) - 1);
        normalsArr[currentVertexPointer * 3] = currentNorm.x;
        normalsArr[currentVertexPointer * 3 + 1] = currentNorm.y;
        normalsArr[currentVertexPointer * 3 + 2] = currentNorm.z;
    }
}
