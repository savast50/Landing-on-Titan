package project1_2.engine;
import static org.lwjgl.glfw.GLFW.*;

import java.nio.DoubleBuffer;

import org.joml.Vector2f;
import org.lwjgl.BufferUtils;
import org.lwjgl.glfw.GLFW;

public class Input {
    public static boolean isKeyDown(int keyCode){
        return glfwGetKey(WindowManager.getWindow(), keyCode) == GLFW_PRESS;
    }
    public static Vector2f getMousePos(){
        DoubleBuffer xBuffer = BufferUtils.createDoubleBuffer(1);
        DoubleBuffer yBuffer = BufferUtils.createDoubleBuffer(1);
        GLFW.glfwGetCursorPos(WindowManager.getWindow(), xBuffer, yBuffer);
        xBuffer.rewind();
        yBuffer.rewind();
        return new Vector2f((float)xBuffer.get(), (float)yBuffer.get());
    }

    static boolean wasMouseDown = false;
    public static boolean isMouseDown(){
        boolean currentlyDown = GLFW.glfwGetMouseButton(WindowManager.getWindow(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        if (wasMouseDown){
            wasMouseDown = currentlyDown;
            return false;
        }
        else{
            wasMouseDown = currentlyDown;
            return currentlyDown;
        }
    }

    private static float scrollY = 0;
    private static float scrollYOffset = 0;
    public static void setupScrollCallback(){
        glfwSetScrollCallback(WindowManager.getWindow(), (win, xoffset, yoffset) -> {scrollY = (float)yoffset;});
    }
    public static void resetScroll(){
        scrollYOffset = scrollY;
        scrollY = 0;
    }
    public static float getScroll(){
        float y = scrollYOffset;
        return y;
    }
}
