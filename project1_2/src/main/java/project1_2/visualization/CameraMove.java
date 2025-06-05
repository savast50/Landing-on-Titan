package project1_2.visualization;

import project1_2.engine.Input;
import project1_2.engine.Time;
import project1_2.engine.entities.Component;
import project1_2.engine.entities.Transform;

import static org.lwjgl.glfw.GLFW.*;

import org.joml.Vector3f;

public class CameraMove extends Component{
    private Gui gui;
    private Vector3f moveToPos = new Vector3f();

    public CameraMove(){
        this.gui = null;
    }
    public CameraMove(Gui gui){
        this.gui = gui;
    }
    public void setMoveToPos(Vector3f moveToPos){
        this.moveToPos = moveToPos;
    }
    @Override
    public void update(){
        Transform transform = this.getParentEntity().transform();
        Vector3f moveDelta = new Vector3f();
        boolean moved = false;
        if (Input.isKeyDown(GLFW_KEY_W)){
            moveDelta.add(0,0,-1);
            moved = true;
        }
        if (Input.isKeyDown(GLFW_KEY_S)){
            moveDelta.add(0,0,1);
            moved = true;
        }
        if (Input.isKeyDown(GLFW_KEY_D)){
            moveDelta.add(1,0,0);
            moved = true;
        }
        if (Input.isKeyDown(GLFW_KEY_A)){
            moveDelta.add(-1,0,0);
            moved = true;
        }
        if (Input.isKeyDown(GLFW_KEY_Q)){
            moveDelta.add(0,-1,0);
            moved = true;
        }
        if (Input.isKeyDown(GLFW_KEY_E)){
            moveDelta.add(0,1,0);
            moved = true;
        }
        if (moved){
            gui.resetCurrentlyLookingAt();
        }

        moveToPos.add(moveDelta.mul(Time.getDelta() * 250f * gui.getCameraMoveSpeed()));
        
        Vector3f translation = transform.getTranslation().lerp(moveToPos, Time.getDelta() * 10f);
        transform.setTranslation(translation);
    }
    public void zoomInto(Vector3f pos, float radius){
        Vector3f fwd = new Vector3f(pos).sub(getParentEntity().transform().getTranslation()).normalize();
        Vector3f target = pos.sub(fwd.mul(radius * 2f));
        moveToPos = target;
    }
}
