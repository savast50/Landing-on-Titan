package project1_2.visualization;

import project1_2.engine.Input;
import project1_2.engine.Time;
import project1_2.engine.entities.Component;
import project1_2.engine.entities.Transform;

import static org.lwjgl.glfw.GLFW.*;

import org.joml.Vector3f;

public class CameraMove extends Component{
    private Gui gui;
    public CameraMove(){
        this.gui = null;
    }
    public CameraMove(Gui gui){
        this.gui = gui;
    }
    @Override
    public void update(){
        Transform transform = this.getParentEntity().transform();
        Vector3f translation = new Vector3f();
        if (Input.isKeyDown(GLFW_KEY_W)){
            translation.add(0,0,-0.05f);
        }
        if (Input.isKeyDown(GLFW_KEY_S)){
            translation.add(0,0,0.05f);
        }
        if (Input.isKeyDown(GLFW_KEY_D)){
            translation.add(0.05f,0,0);
        }
        if (Input.isKeyDown(GLFW_KEY_A)){
            translation.add(-0.05f,0,0);
        }
        if (Input.isKeyDown(GLFW_KEY_Q)){
            translation.add(0,-0.05f,0);
        }
        if (Input.isKeyDown(GLFW_KEY_E)){
            translation.add(0,0.05f,0);
        }
        transform.translate(translation.mul(Time.getDelta() * 10000f * gui.getCameraMoveSpeed()));
    }
}
