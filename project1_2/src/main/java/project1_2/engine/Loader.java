package project1_2.engine;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.stb.STBImage;
import org.lwjgl.system.MemoryStack;

import project1_2.engine.models.ModelData;

public class Loader {
    
    private List<Integer> vaos = new ArrayList<Integer>();
    private List<Integer> vbos = new ArrayList<Integer>();
    private List<Integer> texs = new ArrayList<Integer>();

    public ModelData loadtoVAO(float[] positions, float[] textureCoords, int[] indices){
        int vaoID = createVAO();
        bindIndicesBuffer(indices);
        storeDataInAttribList(0, 3, positions);
        storeDataInAttribList(1, 2, textureCoords);
        unbindVAO();
        return new ModelData(vaoID, indices.length);
    }
    public int loadPNGTexture(String fileName){        
        int width, height;
        ByteBuffer image;
        try (MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer w = stack.mallocInt(1);
            IntBuffer h = stack.mallocInt(1);
            IntBuffer channels = stack.mallocInt(1);

            byte[] fileBytes = Files.readAllBytes(Paths.get("res/" + fileName + ".png"));
            ByteBuffer fileBuffer = ByteBuffer.allocateDirect(fileBytes.length).put(fileBytes);
            fileBuffer.flip();

            image = STBImage.stbi_load_from_memory(fileBuffer, w, h, channels, 4); // force RGBA
            if (image == null) {
                throw new RuntimeException("Failed to load a texture file!" + STBImage.stbi_failure_reason());
            }
            width = w.get();
            height = h.get();
        }
        catch (IOException e){
            e.printStackTrace();
            throw new RuntimeException("Failed to read a texture file!");
        }

        int textureID = GL11.glGenTextures();
        texs.add(textureID);

        GL11.glBindTexture(GL11.GL_TEXTURE_2D, textureID);
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA8, width, height, 0,
            GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, image);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        STBImage.stbi_image_free(image);

        return textureID;
    } 
    public int loadJPGTexture(String fileName){        
        int width, height;
        ByteBuffer image;
        try (MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer w = stack.mallocInt(1);
            IntBuffer h = stack.mallocInt(1);
            IntBuffer channels = stack.mallocInt(1);
    
            byte[] fileBytes = Files.readAllBytes(Paths.get("res/" + fileName + ".jpg"));
            ByteBuffer fileBuffer = ByteBuffer.allocateDirect(fileBytes.length).put(fileBytes);
            fileBuffer.flip();
    
            // Load the image as RGBA (force the 4 channels even if it's a JPG without alpha)
            image = STBImage.stbi_load_from_memory(fileBuffer, w, h, channels, 4); // force RGBA
            if (image == null) {
                throw new RuntimeException("Failed to load a texture file!" + STBImage.stbi_failure_reason());
            }
            width = w.get();
            height = h.get();
        }
        catch (IOException e){
            e.printStackTrace();
            throw new RuntimeException("Failed to read a texture file!");
        }
    
        int textureID = GL11.glGenTextures();
        texs.add(textureID);
        
    
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, textureID);
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA8, width, height, 0,
            GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, image);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        STBImage.stbi_image_free(image);
    
        return textureID;
    }

    public void cleanup(){
        for(int vao:vaos){
            GL30.glDeleteVertexArrays(vao);
        }
        for(int vbo:vbos){
            GL30.glDeleteBuffers(vbo);
        }
        for(int tex:texs){
            GL30.glDeleteTextures(tex);
        }
    }
    private int createVAO(){
        int vaoID = GL30.glGenVertexArrays();
        vaos.add(vaoID);
        GL30.glBindVertexArray(vaoID);
        return vaoID;
    }
    private void storeDataInAttribList(int attribNum, int coordSize, float[] positions){
        int vboID = GL15.glGenBuffers();
        vbos.add(vboID);
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, vboID);
        FloatBuffer buffer = storeDataInFBuffer(positions);
        GL15.glBufferData(GL15.GL_ARRAY_BUFFER, buffer, GL15.GL_STATIC_DRAW);
        GL20.glVertexAttribPointer(attribNum, coordSize, GL11.GL_FLOAT, false, 0, 0);
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, 0);
    }
    private void unbindVAO(){
        GL30.glBindVertexArray(0);
    }
    private void bindIndicesBuffer(int[] indices){
        int vboID = GL15.glGenBuffers();
        vbos.add(vboID);
        GL15.glBindBuffer(GL15.GL_ELEMENT_ARRAY_BUFFER, vboID);
        IntBuffer buffer = storeDataInIBuffer(indices);
        GL15.glBufferData(GL15.GL_ELEMENT_ARRAY_BUFFER, buffer, GL15.GL_STATIC_DRAW);
    }
    private IntBuffer storeDataInIBuffer(int[] indices){
        IntBuffer buffer = BufferUtils.createIntBuffer(indices.length);
        buffer.put(indices);
        buffer.flip();
        return buffer;
    }
    private FloatBuffer storeDataInFBuffer(float[] positions){
        FloatBuffer buffer = BufferUtils.createFloatBuffer(positions.length);
        buffer.put(positions);
        buffer.flip(); //finished writing
        return buffer;
    }
}
