package project1_2.engine.entities;

import org.joml.Matrix4f;

import project1_2.engine.util.Math;

public class Camera extends Component{
    @Override
    public void onAdded(){
        Entity entity = getParentEntity();
        entity.getScene().cameraAdded(entity);
    }
    @Override
    public void onRemoved(){
        Entity entity = getParentEntity();
        entity.getScene().cameraRemoved();
    }

    public Matrix4f getViewMatrix(){
        Transform transform = getParentEntity().transform();
        Matrix4f viewMatrix = Math.createViewMatrix(transform.getTranslation(), transform.getRotation());
        return viewMatrix;
    }
}
