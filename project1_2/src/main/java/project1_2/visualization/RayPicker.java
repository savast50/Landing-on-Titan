package project1_2.visualization;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import project1_2.engine.entities.Camera;

public class RayPicker {

    public static List<RayPickerComponent> getHoveredObjects(
            float mouseX, float mouseY,
            int screenWidth, int screenHeight,
            Camera camera,
            Matrix4f cameraProjectionMatrix,
            List<RayPickerComponent> objects
    ) {
        float x = (2.0f * mouseX) / screenWidth - 1.0f;
        float y = 1.0f - (2.0f * mouseY) / screenHeight;

        Vector4f rayClip = new Vector4f(x, y, -1.0f, 1.0f);

        Matrix4f proj = cameraProjectionMatrix;
        Vector4f rayEye = proj.invert(new Matrix4f()).transform(rayClip);
        rayEye.z = -1.0f;
        rayEye.w = 0.0f;

        Matrix4f view = camera.getViewMatrix();
        Vector4f rayWorld4 = view.invert(new Matrix4f()).transform(rayEye);
        Vector3f rayDir = new Vector3f(rayWorld4.x, rayWorld4.y, rayWorld4.z).normalize();

        Vector3f rayOrigin = camera.getParentEntity().transform().getTranslation();

        List<RayPickerComponent> hovered = new ArrayList<>();

        for (RayPickerComponent obj : objects) {
            Vector3f oc = new Vector3f(rayOrigin).sub(obj.tf.getTranslation());
            float a = rayDir.dot(rayDir);
            float b = 2.0f * oc.dot(rayDir);
            float radius = obj.tf.getScale().x;
            float c = oc.dot(oc) - radius * radius;
            float discriminant = b * b - 4 * a * c;

            if (discriminant >= 0) {
                float t1 = (-b - (float)Math.sqrt(discriminant)) / (2.0f * a);
                float t2 = (-b + (float)Math.sqrt(discriminant)) / (2.0f * a);
                if (t1 >= 0 || t2 >= 0) {
                    hovered.add(obj);
                }
            }
        }

        return hovered;
    }
}