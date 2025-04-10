package project1_2.visualization;

import imgui.ImGui;
import imgui.flag.ImGuiCond;
import project1_2.engine.ui.ImGuiLayer;

public class ImGuiTest implements ImGuiLayer{
    private boolean showText = false;
    public void imgui() {
        ImGui.setNextWindowSize(300,300, ImGuiCond.FirstUseEver);
        ImGui.begin("Cool Window");
        if (ImGui.button("I am a button")) {
            showText = true;
        }

        if (showText) {
            ImGui.text("You clicked a button");
            ImGui.sameLine();
            if (ImGui.button("Stop showing text")) {
                showText = false;
            }
        }
        ImGui.end();
    }
}
