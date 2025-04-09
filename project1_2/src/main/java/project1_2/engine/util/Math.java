package project1_2.engine.util;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class Math {
    public static Matrix4f createTransformationMatrix(Vector3f translation, Quaternionf rotation, Vector3f scale){
        Matrix4f matrix = new Matrix4f();
        matrix.identity();
        matrix.translate(translation);
        matrix.rotate(rotation);
        matrix.scale(scale);
        return matrix;
    }
    public static Matrix4f createViewMatrix(Vector3f translation, Quaternionf rotation){
        Matrix4f matrix = new Matrix4f();
        matrix.identity();
        matrix.rotate(rotation);
        matrix.translate(translation.negate());
        return matrix;
    }
    public static float deg2rad(float deg){
        return (float)java.lang.Math.toRadians((double)deg);
    }
}
