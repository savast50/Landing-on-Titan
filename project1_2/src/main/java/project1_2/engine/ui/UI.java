package project1_2.engine.ui;

import static org.lwjgl.glfw.GLFW.glfwDestroyWindow;
import static org.lwjgl.glfw.GLFW.glfwTerminate;

import org.lwjgl.glfw.Callbacks;
import org.lwjgl.glfw.GLFW;

import imgui.ImGui;
import imgui.ImGuiIO;
import imgui.flag.ImGuiConfigFlags;
import imgui.gl3.ImGuiImplGl3;
import imgui.glfw.ImGuiImplGlfw;
import project1_2.engine.WindowManager;

public class UI {
    private final ImGuiImplGlfw imGuiGlfw = new ImGuiImplGlfw();
    private final ImGuiImplGl3 imGuiGl3 = new ImGuiImplGl3();

    private ImGuiLayer imguiLayer = null;

    String glslVersion = "#version 130";


    public void setImguiLayer(ImGuiLayer layer){
        this.imguiLayer = layer;
    }

    public void start(){
        initImGui();
        
        ImGuiIO io = ImGui.getIO();
        io.setConfigFlags(ImGuiConfigFlags.None);

        imGuiGlfw.init(WindowManager.getWindow(), true);
        imGuiGl3.init(glslVersion);
    }

    private void initImGui() {
        ImGui.createContext();
        ImGuiIO io = ImGui.getIO();
        io.addConfigFlags(ImGuiConfigFlags.ViewportsEnable);
        io.setIniFilename(null);
    }
    public void update(){
        imGuiGlfw.newFrame();
        ImGui.newFrame();

        if (imguiLayer != null){
            imguiLayer.imgui();
        }

        ImGui.render();
        imGuiGl3.renderDrawData(ImGui.getDrawData());

        if (ImGui.getIO().hasConfigFlags(ImGuiConfigFlags.ViewportsEnable)) {
            final long backupWindowPtr = org.lwjgl.glfw.GLFW.glfwGetCurrentContext();
            ImGui.updatePlatformWindows();
            ImGui.renderPlatformWindowsDefault();
            GLFW.glfwMakeContextCurrent(backupWindowPtr);
        }
    }
    public void cleanup(){
        imGuiGl3.dispose();
        imGuiGlfw.dispose();
        ImGui.destroyContext();
        Callbacks.glfwFreeCallbacks(WindowManager.getWindow());
        glfwDestroyWindow(WindowManager.getWindow());
        glfwTerminate();
    }
}
