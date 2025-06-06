package project1_2.visualization;

import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.BufferUtils;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.*;

import project1_2.engine.entities.Camera;
import project1_2.engine.entities.Component;
import project1_2.engine.render.Renderer;

public class LineRenderer extends Component {
    private int vao, vbo, shaderProgram;
    private final int MAX_LINES = 2048;
    private int locProjection, locView, locModel, locColor;

    float[] lineVertices;

    Renderer renderer;
    Camera camera;

    private Vector4f col;

    public LineRenderer(Renderer renderer, Camera camera){
        this.renderer = renderer;
        this.camera = camera;
    }
    public void setColor(Vector4f col){
        this.col = col;
    }
    public void setVertices(List<Vector3f> vertices){
        lineVertices = new float[vertices.size() * 3];
        for (int i = 0; i < vertices.size(); i++){
            Vector3f v = vertices.get(i);
            lineVertices[3 * i] = v.x; 
            lineVertices[3 * i + 1] = v.y; 
            lineVertices[3 * i + 2] = v.z;
        }
    }
    @Override
    public void onAdded(){
        
        vao = glGenVertexArrays();
        glBindVertexArray(vao);

        vbo = glGenBuffers();
        glBindBuffer(GL_ARRAY_BUFFER, vbo);
        glBufferData(GL_ARRAY_BUFFER, MAX_LINES * 2 * 3 * Float.BYTES, GL_DYNAMIC_DRAW); // 2 verts per line, 3 floats per vertex

        glVertexAttribPointer(0, 3, GL_FLOAT, false, 3 * Float.BYTES, 0);
        glEnableVertexAttribArray(0);

        glBindVertexArray(0);

        
        String vertexShaderSrc = """
            #version 330 core
            layout(location = 0) in vec3 aPos;
            uniform mat4 projection;
            uniform mat4 view;
            uniform mat4 model;
            void main() {
                gl_Position = projection * view * model * vec4(aPos, 1.0);
            }
        """;

        String fragmentShaderSrc = """
            #version 330 core
            out vec4 FragColor;
            uniform vec4 color;
            void main() {
                FragColor = color;
            }
        """;

        int vertexShader = compileShader(GL_VERTEX_SHADER, vertexShaderSrc);
        int fragmentShader = compileShader(GL_FRAGMENT_SHADER, fragmentShaderSrc);
        shaderProgram = glCreateProgram();
        glAttachShader(shaderProgram, vertexShader);
        glAttachShader(shaderProgram, fragmentShader);
        glLinkProgram(shaderProgram);

        if (glGetProgrami(shaderProgram, GL_LINK_STATUS) == GL_FALSE)
            throw new RuntimeException("Shader linking failed:\n" + glGetProgramInfoLog(shaderProgram));

        glDeleteShader(vertexShader);
        glDeleteShader(fragmentShader);

        // === Get uniform locations ===
        glUseProgram(shaderProgram);
        locProjection = glGetUniformLocation(shaderProgram, "projection");
        locView = glGetUniformLocation(shaderProgram, "view");
        locModel = glGetUniformLocation(shaderProgram, "model");
        locColor = glGetUniformLocation(shaderProgram, "color");
        glUseProgram(0);
    }

    private final FloatBuffer matrixBuffer = BufferUtils.createFloatBuffer(16);
    private final FloatBuffer vertexBuffer = BufferUtils.createFloatBuffer(MAX_LINES * 2 * 3);

    public void render(){
        Matrix4f view = camera.getViewMatrix();
        Matrix4f projection = renderer.getProjectionMatrix();


        glUseProgram(shaderProgram);

        // Upload matrices
        glUniformMatrix4fv(locProjection, false, projection.get(matrixBuffer));
        glUniformMatrix4fv(locView, false, view.get(matrixBuffer.clear()));
        glUniformMatrix4fv(locModel, false, new Matrix4f().identity().get(matrixBuffer.clear())); // Model = identity

        // Set color (RGBA)
        glUniform4f(locColor, col.x, col.y, col.z, col.w); // red

        // Upload vertex data
        vertexBuffer.clear();
        vertexBuffer.put(lineVertices).flip();

        glBindVertexArray(vao);
        glBindBuffer(GL_ARRAY_BUFFER, vbo);
        glBufferSubData(GL_ARRAY_BUFFER, 0, vertexBuffer);

        // Enable depth test
        glEnable(GL_DEPTH_TEST);

        // Draw lines (2 vertices per line)
        glDrawArrays(GL_LINES, 0, lineVertices.length / 3);

        glBindVertexArray(0);
        glUseProgram(0);

    }

    private int compileShader(int type, String source) {
        int shader = glCreateShader(type);
        glShaderSource(shader, source);
        glCompileShader(shader);
        if (glGetShaderi(shader, GL_COMPILE_STATUS) == GL_FALSE)
            throw new RuntimeException("Shader compile error:\n" + glGetShaderInfoLog(shader));
        return shader;
    }
}
