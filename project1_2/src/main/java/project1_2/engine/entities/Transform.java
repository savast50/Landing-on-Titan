package project1_2.engine.entities;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import project1_2.engine.util.Math;

public class Transform extends Component{
    private Vector3f translation;
    private Quaternionf rotation;
    private Vector3f scale;

    private Matrix4f transformationMatrix = new Matrix4f().identity();;

    public Transform(){
        this.translation = new Vector3f(0,0,0);
        this.rotation = new Quaternionf().identity();
        this.scale = new Vector3f(1,1,1);
        updateTransformationMatrix();
    }
    public Transform(Vector3f translation, Quaternionf rotation, Vector3f scale){
        this.translation = translation;
        this.rotation = rotation;
        this.scale = scale;
    }
    //Translation
    public void setTranslation(Vector3f translation){
        this.translation = translation;
        updateTransformationMatrix();
    }
    public void setTranslation(float x, float y, float z){
        this.translation = new Vector3f(x,y,z);
        updateTransformationMatrix();
    }
    public Vector3f getTranslation(){
        return new Vector3f(this.translation);
    }
    public void translate(Vector3f delta){
        this.translation.add(delta);
        updateTransformationMatrix();
    }
    public void translate(float x, float y, float z){
        this.translation.add(x, y, z);
        updateTransformationMatrix();
    }
    //Rotation
    public void setRotation(Quaternionf rotation){
        this.rotation = rotation;
        updateTransformationMatrix();
    }
    public void setRotation(Vector3f eulerAngles){
        this.rotation = new Quaternionf().rotationXYZ(eulerAngles.x, eulerAngles.y, eulerAngles.z);
        updateTransformationMatrix();
    }
    public void rotate(float degrees, Vector3f axis){
        float angle = Math.deg2rad(degrees);
        this.rotation.rotateAxis(angle, axis);
        updateTransformationMatrix();
    }
    public Quaternionf getRotation(){
        return new Quaternionf(this.rotation);
    }
    public Vector3f getRotationEulerAngles(){
        Vector3f eulerAngles = new Vector3f();
        this.rotation.getEulerAnglesXYZ(eulerAngles);
        return eulerAngles;
    }
    public Vector3f getForward(){
        Vector3f defaultForward = new Vector3f(0,0,-1);
        Vector3f forward = new Vector3f();
        rotation.transform(defaultForward, forward);
        return forward.normalize();
    }
    //Scale
    public void setScale(Vector3f scale){
        this.scale = scale;
        updateTransformationMatrix();
    }
    public Vector3f getScale(){
        return new Vector3f(this.scale);
    }
    //Matrix
    private void updateTransformationMatrix(){
        this.transformationMatrix = Math.createTransformationMatrix(translation, rotation, scale);
    }
    public Matrix4f getTransformationMatrix(){
        return this.transformationMatrix;
    }
}
