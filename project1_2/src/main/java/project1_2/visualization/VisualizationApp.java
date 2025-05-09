package project1_2.visualization;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.joml.Vector3f;

import project1_2.Physics.CSVreader;
import project1_2.engine.App;
import project1_2.engine.Loader;
import project1_2.engine.OBJLoader;
import project1_2.engine.Time;
import project1_2.engine.entities.Camera;
import project1_2.engine.entities.Entity;
import project1_2.engine.entities.Scene;
import project1_2.engine.render.ModelData;
import project1_2.engine.render.TexturedModel;
import project1_2.engine.textures.ModelTexture;

public class VisualizationApp extends App {
    private static final float VISUAL_SCALE = 1e-7f;
    private static final float SIMULATION_SPEED = 5000f;
    private float frameAccumulator = 0f;

    private CSVreader csv;                     // header-aware reader
    private Map<String,Integer> colIndex;      // maps "Earth_x" → column index
    private int currentFrame = 0;

    // Planet entities
    private Entity sun, mercury, venus, earth, moon, mars, jupiter, saturn, titan, uranus, neptune;
    // Probe entity
    private Entity probeEntity;

    public VisualizationApp() {
        super("Solar system RK4", 1280, 720);
    }

    @Override
    public void start() {
        // 1) load model & textures
        Scene scene = super.scene();
        Loader loader = super.loader();
        ModelData sphere = OBJLoader.loadOBJModel("sphere", loader);

        TexturedModel sunModel     = new TexturedModel(sphere, new ModelTexture(loader.loadJPGTexture("sun")));
        TexturedModel mercuryModel = new TexturedModel(sphere, new ModelTexture(loader.loadJPGTexture("mercury")));
        TexturedModel venusModel   = new TexturedModel(sphere, new ModelTexture(loader.loadJPGTexture("venus_surface")));
        TexturedModel earthModel   = new TexturedModel(sphere, new ModelTexture(loader.loadJPGTexture("earth_albedo")));
        TexturedModel moonModel    = new TexturedModel(sphere, new ModelTexture(loader.loadJPGTexture("moon")));
        TexturedModel marsModel    = new TexturedModel(sphere, new ModelTexture(loader.loadJPGTexture("mars")));
        TexturedModel jupModel     = new TexturedModel(sphere, new ModelTexture(loader.loadJPGTexture("jupiter")));
        TexturedModel satModel     = new TexturedModel(sphere, new ModelTexture(loader.loadJPGTexture("saturn")));
        TexturedModel titanModel   = new TexturedModel(sphere, new ModelTexture(loader.loadJPGTexture("titan")));
        TexturedModel uraModel     = new TexturedModel(sphere, new ModelTexture(loader.loadJPGTexture("uranus")));
        TexturedModel nepModel     = new TexturedModel(sphere, new ModelTexture(loader.loadJPGTexture("neptune")));
        TexturedModel probeModel   = new TexturedModel(sphere, new ModelTexture(loader.loadJPGTexture("red"))); // Probe texture

        // 2) spawn all planets
        sun     = spawn(scene, sunModel);
        mercury = spawn(scene, mercuryModel);
        venus   = spawn(scene, venusModel);
        earth   = spawn(scene, earthModel);
        moon    = spawn(scene, moonModel);
        mars    = spawn(scene, marsModel);
        jupiter = spawn(scene, jupModel);
        saturn  = spawn(scene, satModel);
        titan   = spawn(scene, titanModel);
        uranus  = spawn(scene, uraModel);
        neptune = spawn(scene, nepModel);
        probeEntity = spawn(scene, probeModel); // Spawn probe
        probeEntity.transform().setScale(new Vector3f(0.3f, 0.3f, 0.3f)); // Make probe smaller

        // 3) load the RK4 CSV
        csv = new CSVreader();
        try {
            csv.parse("rk4_output_refactored_test.csv");
        } catch (IOException e) {
            throw new RuntimeException("Failed to load rk4_output.csv", e);
        }
        // 4) build a quick col→index map from the header
        colIndex = new HashMap<>();
        List<String> headers = csv.getHeaders();
        for (int i = 0; i < headers.size(); i++) {
            colIndex.put(headers.get(i), i);
        }

        // 5) camera
        Entity cam = scene.spawn();
        cam.addComponent(new Camera());       // your existing Camera component
        cam.addComponent(new CameraMove());   // ← this gives you WASD/QE movement
        cam.transform().setTranslation(0, 0, 80);
    }

    private Entity spawn(Scene scene, TexturedModel model) {
        Entity e = scene.spawn();
        e.addComponent(model);
        return e;
    }

    @Override
    public void update() {
        if (csv.getRows().isEmpty()) return;

        // Wrap if we’ve reached the end
        if (currentFrame >= csv.getRows().size()) {
            currentFrame = 0;
        }

        // How many steps to move this frame?
        float delta = Time.getDelta();  // seconds since last frame
        frameAccumulator += SIMULATION_SPEED * delta;
        int advance = (int) frameAccumulator;
        frameAccumulator -= advance;
        currentFrame = (currentFrame + advance) % csv.getRows().size();
        if (advance == 0) {
            // ensure at least one step if SIMULATION_SPEED * delta < 1
            currentFrame = (currentFrame + 1) % csv.getRows().size();
        }

        double[] row = csv.getRows().get(currentFrame);

        // Grab Sun’s real coords
        float sx = (float) row[colIndex.get("Sun_x")];
        float sy = (float) row[colIndex.get("Sun_y")];
        float sz = (float) row[colIndex.get("Sun_z")];

        // Sun fixed at origin
        sun.transform().setTranslation(0f, 0f, 0f);

        // Now place each planet relative to the Sun, scaled down
        placeScaled(mercury, row, "Mercury_x", "Mercury_y", "Mercury_z", sx, sy, sz);
        placeScaled(venus,   row, "Venus_x",   "Venus_y",   "Venus_z",   sx, sy, sz);
        placeScaled(earth,   row, "Earth_x",   "Earth_y",   "Earth_z",   sx, sy, sz);
        placeScaled(moon,    row, "Moon_x",    "Moon_y",    "Moon_z",    sx, sy, sz);
        placeScaled(mars,    row, "Mars_x",    "Mars_y",    "Mars_z",    sx, sy, sz);
        placeScaled(jupiter, row, "Jupiter_x", "Jupiter_y", "Jupiter_z", sx, sy, sz);
        placeScaled(saturn,  row, "Saturn_x",  "Saturn_y",  "Saturn_z",  sx, sy, sz);
        placeScaled(titan,   row, "Titan_x",   "Titan_y",   "Titan_z",   sx, sy, sz);
        placeScaled(uranus,  row, "Uranus_x",  "Uranus_y",  "Uranus_z",  sx, sy, sz);
        placeScaled(neptune, row, "Neptune_x", "Neptune_y", "Neptune_z", sx, sy, sz);
        // Update probe position
        if (colIndex.containsKey("Probe_x")) { // Check if probe data exists
            placeScaled(probeEntity, row, "Probe_x", "Probe_y", "Probe_z", sx, sy, sz);
        }
    }

    /** Factor out the recenter+scale logic */
    private void placeScaled(Entity e, double[] row,
                             String xCol, String yCol, String zCol,
                             float sx, float sy, float sz) {
        float x = (((float)row[colIndex.get(xCol)] - sx) * VISUAL_SCALE);
        float y = (((float)row[colIndex.get(yCol)] - sy) * VISUAL_SCALE);
        float z = (((float)row[colIndex.get(zCol)] - sz) * VISUAL_SCALE);
        e.transform().setTranslation(new Vector3f(x, y, z));
    }



    /** Helper: set an entity’s transform from three named columns in the CSV */
    private void apply(Entity e, double[] row,
                       String timeCol, String xCol, String yCol, String zCol) {
        // Note: we ignore the time column here, but you could read it if needed:
        // float t = (float) row[colIndex.get(timeCol)];
        float x = (float) row[colIndex.get(xCol)];
        float y = (float) row[colIndex.get(yCol)];
        float z = (float) row[colIndex.get(zCol)];
        e.transform().setTranslation(new Vector3f(x, y, z));
    }

    @Override
    public void stop() {
        // no-op
    }

    public static void main(String[] args) {
        new VisualizationApp().run();
    }
}
