package project1_2.engine.shaders;

import org.joml.Matrix4f;
import org.joml.Vector4f;

public class StaticShader extends ShaderProgram{
    private static final String VERTEX_FILE = "project1_2/src/main/java/project1_2/engine/shaders/vert.txt";
    private static final String FRAGMENT_FILE = "project1_2/src/main/java/project1_2/engine/shaders/frag.txt";

    protected int locationTransformationMatrix;
    protected int locationProjectionMatrix;
    protected int locationViewMatrix;
    protected int locationColor;

    public StaticShader(){
        super(VERTEX_FILE, FRAGMENT_FILE);
    }
    @Override
    protected void getAllUniformLocations() {
        locationTransformationMatrix = super.getUniformLocation("transformationMatrix");
        locationProjectionMatrix = super.getUniformLocation("projectionMatrix");
        locationViewMatrix = super.getUniformLocation("viewMatrix");
        locationColor = super.getUniformLocation("color");
    }
    @Override
    protected void bindAttribs() {
        super.bindAttrib(0, "position");
        super.bindAttrib(1, "textureCoords");
    }
    public void loadTransformationMatrix(Matrix4f matrix){
        super.loadMatrix4(locationTransformationMatrix, matrix);
    }
    public void loadProjectionMatrix(Matrix4f matrix){
        super.loadMatrix4(locationProjectionMatrix, matrix);
    }
    public void loadViewMatrix(Matrix4f matrix){
        super.loadMatrix4(locationViewMatrix, matrix);
    }
    public void loadColor(Vector4f color){
        super.loadVector4(locationColor, color);
    }
}
