package project1_2.visualization;

import org.joml.Vector2f;
import org.joml.Vector3f;

import project1_2.Physics.CSVreader;
import project1_2.engine.App;
import project1_2.engine.Input;
import project1_2.engine.Loader;
import project1_2.engine.WindowManager;
import project1_2.engine.entities.Camera;
import project1_2.engine.entities.Entity;
import project1_2.engine.entities.Scene;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class VisualizationApp extends App {
    private static final float VISUAL_SCALE = 1e-7f;

    private CSVreader csv;                     // header-aware reader
    private Map<String,Integer> colIndex;      // maps "Earth_x" → column index
    private int currentFrame = 0;

    // Planet entities
    private ObjectSpawner objectSpawner;

    //UI
    private Gui gui;

    //Camera
    private Entity cam;

    Entity lineRenderer;

    public VisualizationApp() {
        super("Solar system RK4", 1280, 720);
        this.gui = new Gui();
        this.ui().setImguiLayer(gui);
    }

    @Override
    public void start() {
        // 1) load model & textures
        Scene scene = super.scene();
        Loader loader = super.loader();

        
        // 5) camera
        cam = scene.spawn();
        cam.addComponent(new Camera());
        cam.addComponent(new CameraMove(gui));
        cam.transform().setTranslation(0, 0, 80);
        cam.getComponent(CameraMove.class).setMoveToPos(new Vector3f(0, 0, 80));

        objectSpawner = new ObjectSpawner();
        objectSpawner.spawnObjects(scene, loader, renderer(), cam.getComponent(Camera.class));

        // 2b) set "realistic but not to scale" sizes (relative to Earth = 1.0f)
        scalePlanets();

        // 3) load the RK4 CSV
        csv = new CSVreader();
        try {
            csv.parse("rk4_outputFinal.csv");
        } catch (IOException e) {
            throw new RuntimeException("Failed to load rk4_output.csv", e);
        }
        // 4) build a quick col→index map from the header
        colIndex = new HashMap<>();
        List<String> headers = csv.getHeaders();
        for (int i = 0; i < headers.size(); i++) {
            colIndex.put(headers.get(i), i);
        }


        lineRenderer = scene.spawn();
        LineRenderer line = new LineRenderer(renderer(), cam.getComponent(Camera.class));
        List<Vector3f> lineVerts = new ArrayList<>();
        lineVerts.add(new Vector3f(0,0,0));
        lineVerts.add(new Vector3f(0,0,1));
        lineVerts.add(new Vector3f(0,1,1));
        line.setVertices(lineVerts);

        lineRenderer.addComponent(line);
    }
    @Override
    public void update() {
        if (csv.getRows().isEmpty()) return;

        if (currentFrame >= csv.getRows().size()) {
            currentFrame = 0;
        }

        float time = gui.getTime();
        int currentFrame = (int)(time * csv.getRows().size());
        currentFrame = clamp(currentFrame, 0, csv.getRows().size() - 1);

        double[] row = csv.getRows().get(currentFrame);

        float sx = (float) row[colIndex.get("Sun_x")];
        float sy = (float) row[colIndex.get("Sun_y")];
        float sz = (float) row[colIndex.get("Sun_z")];

        objectSpawner.planets.get("sun").transform().setTranslation(0f, 0f, 0f);

        updatePlanetPos("mercury", row, "Mercury_x", "Mercury_y", "Mercury_z", sx, sy, sz);
        updatePlanetPos("venus",   row, "Venus_x",   "Venus_y",   "Venus_z",   sx, sy, sz);
        updatePlanetPos("earth",   row, "Earth_x",   "Earth_y",   "Earth_z",   sx, sy, sz);
        updatePlanetPos("moon",    row, "Moon_x",    "Moon_y",    "Moon_z",    sx, sy, sz);
        updatePlanetPos("mars",    row, "Mars_x",    "Mars_y",    "Mars_z",    sx, sy, sz);
        updatePlanetPos("jupiter", row, "Jupiter_x", "Jupiter_y", "Jupiter_z", sx, sy, sz);
        updatePlanetPos("saturn",  row, "Saturn_x",  "Saturn_y",  "Saturn_z",  sx, sy, sz);
        updatePlanetPos("titan",   row, "Titan_x",   "Titan_y",   "Titan_z",   sx, sy, sz);
        updatePlanetPos("uranus",  row, "Uranus_x",  "Uranus_y",  "Uranus_z",  sx, sy, sz);
        updatePlanetPos("neptune", row, "Neptune_x", "Neptune_y", "Neptune_z", sx, sy, sz);
        updatePlanetPos("probe",   row, "Probe_x",   "Probe_y",   "Probe_z",   sx, sy, sz);
        
        scalePlanets();

        raycastPick();

        for (String planetName : objectSpawner.planets.keySet()) {
            String name = planetName.substring(0, 1).toUpperCase() + planetName.substring(1);

            List<Vector3f> lineVerts = new ArrayList<>();
            for (int i = 0; i < csv.getRows().size(); i+=100){
                double[] row_ = csv.getRows().get(i);
                float x = ((float)row_[colIndex.get(name + "_x")] - sx) * VISUAL_SCALE;
                float y = ((float)row_[colIndex.get(name + "_y")] - sy) * VISUAL_SCALE;
                float z = ((float)row_[colIndex.get(name + "_z")] - sz) * VISUAL_SCALE;
                Vector3f v = new Vector3f(x,y,z);
                lineVerts.add(v);
                if (i >= currentFrame){
                    break;
                }
            }
            if (lineVerts.size() %2 != 0){
                lineVerts.add(lineVerts.get(lineVerts.size() - 1));
            }
            objectSpawner.planets.get(planetName).getComponent(LineRenderer.class).setVertices(lineVerts);            
        }
    }
    private void raycastPick(){
        Vector2f mousePos = Input.getMousePos();
        List<RayPickerComponent> components = new ArrayList<>();
        for (Entity e : objectSpawner.planets.values()) {
            components.add(e.getComponent(RayPickerComponent.class));
        }

        List<RayPickerComponent> picked = RayPicker.getHoveredObjects(mousePos.x, mousePos.y, WindowManager.getWindowSize()[0], WindowManager.getWindowSize()[1], cam.getComponent(Camera.class), renderer().getProjectionMatrix(), components);
        if (!picked.isEmpty()){
            RayPickerComponent pickedComp = picked.get(0);
            Entity e = pickedComp.getParentEntity();
            if (Input.isMouseDown()){
                String planetName = objectSpawner.entityToPlanetName.get(e);
                gui.setCurrentlyLookingAt(planetName);
                float radius = e.transform().getScale().x;
                cam.getComponent(CameraMove.class).zoomInto(e.transform().getTranslation(), radius);
            }
        } 
    }
    private void scalePlanets(){
        float s = gui.getPlanetScale();

        for (String planetName : objectSpawner.planets.keySet()) {
            float radius = objectSpawner.planetRadii.get(planetName) * VISUAL_SCALE;
            float comfRadius = objectSpawner.planetComfortableRadii.get(planetName);

            Entity e = objectSpawner.planets.get(planetName);
            
            float scale = radius + (comfRadius - radius) * (float)Math.pow(s, 1f);
            e.transform().setScale(new Vector3f(scale));
        }
    }

    private void updatePlanetPos(String planetName, double[] row,
                             String xCol, String yCol, String zCol,
                             float sx, float sy, float sz) {
        Entity e = objectSpawner.planets.get(planetName);

        float x = ((float)row[colIndex.get(xCol)] - sx) * VISUAL_SCALE;
        float y = ((float)row[colIndex.get(yCol)] - sy) * VISUAL_SCALE;
        float z = ((float)row[colIndex.get(zCol)] - sz) * VISUAL_SCALE;
        e.transform().setTranslation(new Vector3f(x, y, z));
    }
    int clamp(int v, int min, int max){
        if (v < min){
            v = min;
        }
        if (v > max){
            v = max;
        }
        return v;
    }
    @Override
    public void lateUpdate(){
        for (Entity e : objectSpawner.planets.values()) {
            e.getComponent(LineRenderer.class).render();
        }
    }

    @Override
    public void stop() {
        // no-op
    }

    public static void main(String[] args) {
        new VisualizationApp().run();
    }
}
