package project1_2.visualization;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

import imgui.ImGui;
import imgui.flag.ImGuiCond;
import project1_2.engine.Time;
import project1_2.engine.ui.ImGuiLayer;

public class Gui implements ImGuiLayer{

    private float[] currentTime = new float[]{0.0f};
    private boolean isPlaying = false;
    private float[] playSpeed = new float[]{0.01f};
    private float[] cameraMoveSpeed = new float[]{1f};
    private float[] planetScale = new float[]{1f};
    private Optional<String> currentlyLookingAt = Optional.empty();

    public void imgui() {
        ImGui.setNextWindowSize(300,300, ImGuiCond.FirstUseEver);
        ImGui.begin("Date Timeline");
        ImGui.text("Selected date: " + getDate());
        ImGui.sliderFloat("", currentTime, 0f, 1f);

        if (ImGui.button(isPlaying ? "Pause" : "Play")) {
            isPlaying = !isPlaying;
        }
        ImGui.sliderFloat("Simulation speed", playSpeed, 0.001f, 1f);
        ImGui.sliderFloat("Camera move speed", cameraMoveSpeed, 0.01f, 5f);
        ImGui.sliderFloat("Planet scale", planetScale, 0.01f, 1f);

        if (currentlyLookingAt.isPresent()){
            ImGui.text("Currently looking at: " + currentlyLookingAt.get());
        }

        ImGui.end();
        if (isPlaying) {
            float deltaTime = Time.getDelta();
            currentTime[0] += deltaTime * playSpeed[0];
            if (currentTime[0] > 1) {
                currentTime[0] = 1;
                isPlaying = false;
            }
        }
    }
    String getDate(){
        LocalDateTime startDate = LocalDateTime.of(2025, 4, 1, 0, 0);
        LocalDateTime endDate = LocalDateTime.of(2026, 4, 1, 0, 0);
        ZoneOffset zone = ZoneOffset.UTC;
        long startEpoch = startDate.toEpochSecond(zone);
        long endEpoch = endDate.toEpochSecond(zone);
        long interpolatedEpoch = (long) (startEpoch + (endEpoch - startEpoch) * getTime());
        LocalDateTime currentDate = LocalDateTime.ofEpochSecond(interpolatedEpoch, 0, zone);
        return currentDate.toLocalDate().toString();
    }
    public float getTime(){
        return this.currentTime[0];
    }
    public float getCameraMoveSpeed(){
        return this.cameraMoveSpeed[0];
    }
    public float getPlanetScale(){
        return this.planetScale[0];
    }
    public void setCurrentlyLookingAt(String string){
        this.currentlyLookingAt = Optional.of(string);
    }
    public void resetCurrentlyLookingAt(){
        this.currentlyLookingAt = Optional.empty();
    }
}
