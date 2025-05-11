package project1_2.engine.shaders;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.FloatBuffer;
import java.nio.file.Files;
import java.nio.file.Path;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

public abstract class ShaderProgram {
    private int programID;
    private int vertexShaderID;
    private int fragmentShaderID;

    private static FloatBuffer matrixBuffer = BufferUtils.createFloatBuffer(4*4); //for 4x4 matrices

    public ShaderProgram(String vertexFile, String fragmentFile){
        vertexShaderID = loadShader(vertexFile, GL20.GL_VERTEX_SHADER);
        fragmentShaderID = loadShader(fragmentFile, GL20.GL_FRAGMENT_SHADER);
        programID = GL20.glCreateProgram();
        GL20.glAttachShader(programID, vertexShaderID);
        GL20.glAttachShader(programID, fragmentShaderID);
        bindAttribs();
        GL20.glLinkProgram(programID);
        GL20.glValidateProgram(programID);
        getAllUniformLocations();
    }
    protected abstract void getAllUniformLocations();

    protected int getUniformLocation(String uniformName){
        return GL20.glGetUniformLocation(programID, uniformName);
    }
    public void start(){
        GL20.glUseProgram(programID);
    }
    public void stop(){
        GL20.glUseProgram(0);
    }
    public void cleanup(){
        stop();
        GL20.glDetachShader(programID, vertexShaderID);
        GL20.glDetachShader(programID, fragmentShaderID);
        GL20.glDeleteShader(vertexShaderID);
        GL20.glDeleteShader(fragmentShaderID);
        GL20.glDeleteProgram(programID);
    }
    protected abstract void bindAttribs();

    protected void bindAttrib(int attrib, String variableName){
        GL20.glBindAttribLocation(programID, attrib, variableName);
    }

    protected void loadFloat(int location, float val){
        GL20.glUniform1f(location, val);
    }
    protected void loadVector3(int location, Vector3f val){
        GL20.glUniform3f(location, val.x, val.y, val.z);
    }
    protected void loadVector4(int location, Vector4f val){
        GL20.glUniform4f(location, val.x, val.y, val.z, val.w);
    }
    protected void loadBoolean(int location, boolean val){
        GL20.glUniform1i(location, val?1:0);
    }
    protected void loadMatrix4(int location, Matrix4f val){
        val.get(matrixBuffer);
        GL20.glUniformMatrix4fv(location, false, matrixBuffer);
    }

    protected static int loadShader(String file, int type) {
        String shaderSource;
        try{
            shaderSource = Files.readString(Path.of(file));
        }
        catch (IOException e){
            System.out.println(e.getMessage());
            System.err.println("Could not compile shader!");
            return 0;
        }
		int shaderID = GL20.glCreateShader(type);
		GL20.glShaderSource(shaderID, shaderSource);
		GL20.glCompileShader(shaderID);
		if (GL20.glGetShaderi(shaderID, GL20.GL_COMPILE_STATUS) == GL11.GL_FALSE){
			System.out.println(GL20.glGetShaderInfoLog(shaderID, 500));
			System.err.println("Could not compile shader!");
			System.exit(-1);
		}
		return shaderID;

    }
}
