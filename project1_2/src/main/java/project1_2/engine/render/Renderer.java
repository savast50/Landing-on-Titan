package project1_2.engine.render;


import static org.lwjgl.glfw.GLFW.glfwSetFramebufferSizeCallback;
import static org.lwjgl.opengl.GL11.glViewport;

import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

import project1_2.engine.WindowManager;
import project1_2.engine.entities.Entity;
import project1_2.engine.shaders.StaticShader;

public class Renderer {
    
    public Renderer(){

    }

    private static final float FOV = 70;
    private static final float NEAR_PLANE = 0.1f;
    private static final float FAR_PLANE = 1000f;

    private Matrix4f projectionMatrix;

    public Renderer(StaticShader shader){
        updateProjectionMatrix(shader);

        glfwSetFramebufferSizeCallback(WindowManager.getWindow(), (window, w, h) -> {
            glViewport(0, 0, w, h);
            updateProjectionMatrix(shader);
            System.out.println("Projection matrix updated");
        });
    }

    public void prepare(){
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glCullFace(GL11.GL_BACK);
        GL11.glFrontFace(GL11.GL_CCW);
        GL11.glClear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
        GL11.glClearColor(0,0,0f,1);
        
        //GL11.glBegin(GL11.GL_LINES);
        //GL11.glVertex3f(0.0f, 0.0f, 0.0f); // Point 1
        //GL11.glVertex3f(1.0f, 1.0f, 1.0f); // Point 2
        //GL11.glEnd();
    }
    public void render(Entity entity, StaticShader shader){


        TexturedModel texturedModel = entity.getTexturedModel();
        if (texturedModel == null){
            return;
        }
        ModelData model = texturedModel.getModelData();

        GL30.glBindVertexArray(model.getVaoID());
        GL20.glEnableVertexAttribArray(0);
        GL20.glEnableVertexAttribArray(1);

        Matrix4f transformationMatrix = entity.transform().getTransformationMatrix();
        shader.loadTransformationMatrix(transformationMatrix);

        shader.loadColor(texturedModel.getColor());

        GL13.glActiveTexture(GL13.GL_TEXTURE0);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, texturedModel.getTexture().getTextureID());
        GL11.glDrawElements(GL11.GL_TRIANGLES, model.getVertexCount(), GL11.GL_UNSIGNED_INT, 0);

        GL20.glDisableVertexAttribArray(0);
        GL20.glDisableVertexAttribArray(1);

        GL30.glBindVertexArray(0);
    }

    private void updateProjectionMatrix(StaticShader shader){
        int[] windowSize = WindowManager.getWindowSize();
        float aspectRatio = (float)windowSize[0] / (float)windowSize[1];
        float yScale = (1f / (float)Math.tan(Math.toRadians((double)FOV / 2.0))) * aspectRatio;
        float xScale = yScale / aspectRatio;
        float frustumLen = FAR_PLANE - NEAR_PLANE;
        projectionMatrix = new Matrix4f();
        projectionMatrix.m00(xScale);
        projectionMatrix.m11(yScale);
        projectionMatrix.m22(-(FAR_PLANE + NEAR_PLANE) / frustumLen);
        projectionMatrix.m23(-1);
        projectionMatrix.m32(-(2 * NEAR_PLANE * FAR_PLANE) / frustumLen);
        projectionMatrix.m33(0);

        shader.start();
        shader.loadProjectionMatrix(projectionMatrix);
        shader.stop();
    }

    public Matrix4f getProjectionMatrix(){
        return this.projectionMatrix;
    }
}
