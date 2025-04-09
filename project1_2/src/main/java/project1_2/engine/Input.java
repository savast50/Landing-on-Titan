package project1_2.engine;
import static org.lwjgl.glfw.GLFW.*;

public class Input {
    public static boolean isKeyDown(int keyCode){
        return glfwGetKey(WindowManager.getWindow(), keyCode) == GLFW_PRESS;
    }
}
