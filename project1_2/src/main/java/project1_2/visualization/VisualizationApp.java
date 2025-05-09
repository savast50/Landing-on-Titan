package project1_2.visualization;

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

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.lwjgl.opengl.GL11.*;

public class VisualizationApp extends App {
    // 1 000 000 km → 1 scene-unit (halved so Titan is in view)
    private static final float VISUAL_SCALE     = 5e-8f;
    // advance one CSV row (1 h) per frame
    private static final float SIMULATION_SPEED = 500f;

    private float frameAccumulator = 0f;
    private CSVreader csv;
    private Map<String,Integer> colIndex;
    private int currentFrame = 0;

    private Entity sun, mercury, venus, earth, moon, mars,
            jupiter, saturn, titan, uranus, neptune, probe;
    private Entity cam;

    public VisualizationApp() {
        super("Solar System + Probe", 1280, 720);
    }

    @Override
    public void start() {
        // enable alpha blending
        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);

        Scene scene = super.scene();
        Loader loader = super.loader();
        ModelData sphere = OBJLoader.loadOBJModel("sphere", loader);

        // load models & textures
        TexturedModel sunModel     = new TexturedModel(sphere, new ModelTexture(loader.loadJPGTexture("sun")));
        TexturedModel mercuryModel = new TexturedModel(sphere, new ModelTexture(loader.loadJPGTexture("mercury")));
        TexturedModel venusModel   = new TexturedModel(sphere, new ModelTexture(loader.loadJPGTexture("venus_surface")));
        TexturedModel earthModel   = new TexturedModel(sphere, new ModelTexture(loader.loadJPGTexture("earth_albedo")));
        TexturedModel moonModel    = new TexturedModel(sphere, new ModelTexture(loader.loadJPGTexture("moon")));
        TexturedModel marsModel    = new TexturedModel(sphere, new ModelTexture(loader.loadJPGTexture("mars")));
        TexturedModel jupModel     = new TexturedModel(sphere, new ModelTexture(loader.loadJPGTexture("jupiter")));
        TexturedModel satModel     = new TexturedModel(sphere, new ModelTexture(loader.loadJPGTexture("saturn")));
        TexturedModel titanModel   = new TexturedModel(sphere, new ModelTexture(loader.loadJPGTexture("mars")));
        TexturedModel uraModel     = new TexturedModel(sphere, new ModelTexture(loader.loadJPGTexture("uranus")));
        TexturedModel nepModel     = new TexturedModel(sphere, new ModelTexture(loader.loadJPGTexture("neptune")));
        TexturedModel probeModel   = new TexturedModel(sphere, new ModelTexture(loader.loadJPGTexture("uranus")));

        // spawn entities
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
        probe   = spawn(scene, probeModel);

        // set more realistic scales
        sun     .transform().setScale(new Vector3f(4f,   4f,   4f));
        mercury .transform().setScale(new Vector3f(0.4f, 0.4f, 0.4f));
        venus   .transform().setScale(new Vector3f(0.9f, 0.9f, 0.9f));
        earth   .transform().setScale(new Vector3f(1f,   1f,   1f));
        moon    .transform().setScale(new Vector3f(0.3f, 0.3f, 0.3f));
        mars    .transform().setScale(new Vector3f(0.53f,0.53f,0.53f));
        jupiter .transform().setScale(new Vector3f(2.5f, 2.5f, 2.5f));
        saturn  .transform().setScale(new Vector3f(2.2f, 2.2f, 2.2f));
        uranus  .transform().setScale(new Vector3f(1.8f, 1.8f, 1.8f));
        neptune .transform().setScale(new Vector3f(1.7f, 1.7f, 1.7f));
        titan   .transform().setScale(new Vector3f(1f,   1f,   1f));
        probe   .transform().setScale(new Vector3f(0.1f, 0.1f, 0.1f));

        // load trajectory CSV
        csv = new CSVreader();
        try {
            csv.parse("rk4_output.csv");
        } catch (IOException e) {
            throw new RuntimeException("Cannot load rk4_output.csv", e);
        }
        colIndex = new HashMap<>();
        List<String> headers = csv.getHeaders();
        for (int i = 0; i < headers.size(); i++) {
            colIndex.put(headers.get(i), i);
        }

        // setup camera
        cam = scene.spawn();
        cam.addComponent(new Camera());
        cam.addComponent(new CameraMove());
        cam.transform().setTranslation(0, 0, 100f);
    }

    private Entity spawn(Scene scene, TexturedModel model) {
        Entity e = scene.spawn();
        e.addComponent(model);
        return e;
    }

    @Override
    public void update() {
        if (csv.getRows().isEmpty()) return;
        if (currentFrame >= csv.getRows().size()) currentFrame = 0;

        // advance simulation
        frameAccumulator += SIMULATION_SPEED * Time.getDelta();
        int adv = (int) frameAccumulator;
        frameAccumulator -= adv;
        currentFrame = (currentFrame + Math.max(adv, 1)) % csv.getRows().size();

        double[] row = csv.getRows().get(currentFrame);

        // keep Sun at origin
        sun.transform().setTranslation(0f, 0f, 0f);
        float sx = (float)row[colIndex.get("Sun_x")];
        float sy = (float)row[colIndex.get("Sun_y")];
        float sz = (float)row[colIndex.get("Sun_z")];

        // place all bodies
        placeScaled(mercury, row, "Mercury_x","Mercury_y","Mercury_z", sx, sy, sz);
        placeScaled(venus,   row, "Venus_x",  "Venus_y",  "Venus_z",   sx, sy, sz);
        placeScaled(earth,   row, "Earth_x",  "Earth_y",  "Earth_z",   sx, sy, sz);
        placeScaled(moon,    row, "Moon_x",   "Moon_y",   "Moon_z",    sx, sy, sz);
        placeScaled(mars,    row, "Mars_x",   "Mars_y",   "Mars_z",    sx, sy, sz);
        placeScaled(jupiter, row, "Jupiter_x","Jupiter_y","Jupiter_z", sx, sy, sz);
        placeScaled(saturn,  row, "Saturn_x", "Saturn_y", "Saturn_z",  sx, sy, sz);
        placeScaled(titan,   row, "Titan_x",  "Titan_y",  "Titan_z",   sx, sy, sz);
        placeScaled(uranus,  row, "Uranus_x", "Uranus_y", "Uranus_z",  sx, sy, sz);
        placeScaled(neptune, row, "Neptune_x","Neptune_y","Neptune_z", sx, sy, sz);
        placeScaled(probe,   row, "Probe_x",  "Probe_y",  "Probe_z",   sx, sy, sz);
    }

    private void placeScaled(Entity e, double[] row,
                             String xCol, String yCol, String zCol,
                             float sx, float sy, float sz) {
        float x = ((float)row[colIndex.get(xCol)] - sx) * VISUAL_SCALE;
        float y = ((float)row[colIndex.get(yCol)] - sy) * VISUAL_SCALE;
        float z = ((float)row[colIndex.get(zCol)] - sz) * VISUAL_SCALE;
        e.transform().setTranslation(new Vector3f(x, y, z));
    }

    @Override public void stop() { }

    public static void main(String[] args) {
        new VisualizationApp().run();
    }
}
