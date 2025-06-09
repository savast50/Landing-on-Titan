package project1_2.visualization;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.joml.Vector4f;

import project1_2.engine.Loader;
import project1_2.engine.OBJLoader;
import project1_2.engine.entities.Camera;
import project1_2.engine.entities.Entity;
import project1_2.engine.entities.Scene;
import project1_2.engine.render.ModelData;
import project1_2.engine.render.Renderer;
import project1_2.engine.render.TexturedModel;
import project1_2.engine.textures.ModelTexture;

public class ObjectSpawner {
    public HashMap<String, Entity> planets = new HashMap<>();
    public HashMap<Entity, String> entityToPlanetName = new HashMap<>();
    public HashMap<String, Float> planetRadii = new HashMap<>();
    public HashMap<String, Float> planetComfortableRadii = new HashMap<>();

    class ObjectSpawnInfo{
        String name;
        String model;
        String texture;
        float radius;
        float comfortableRadius; //for viewing
        Vector4f col;
        public ObjectSpawnInfo(String name, String model, String texture, float radius, float comfortableRadius, Vector4f col){
            this.name = name;
            this.model = model;
            this.texture = texture;
            this.radius = radius;
            this.comfortableRadius = comfortableRadius;
            this.col = col;
        }
    }

    private static final Vector4f BLUE_COLOR = new Vector4f(0.0f, 1.0f, 1.0f, 1.0f);
    private static final Vector4f TRANSPARENT = new Vector4f(0.0f, 0.0f, 0.0f, 0.0f);
    private static final Vector4f RED_COLOR = new Vector4f(1.0f, 0.0f, 0.0f, 0.4f);
    private static final Vector4f GREEN_COLOR = new Vector4f(0.0f, 1.0f, 0.0f, 0.4f);
    private static final Vector4f GRAY_COLOR = new Vector4f(0.5f, 0.5f, 0.5f, 0.9f);

    public void spawnObjects(Scene scene, Loader loader, Renderer renderer, Camera camera){
        List<ObjectSpawnInfo> objects = new ArrayList<>();
        
        objects.add(new ObjectSpawnInfo("probe", "monkey", "neptune", 1000f, 0.5f, BLUE_COLOR));
        objects.add(new ObjectSpawnInfo("sun", "sphere", "sun", 696340f, 4f, TRANSPARENT));
        objects.add(new ObjectSpawnInfo("mercury", "sphere", "mercury", 2439.7f, 0.38f, GRAY_COLOR));
        objects.add(new ObjectSpawnInfo("venus", "sphere", "venus_surface", 6051.8f, 0.95f, RED_COLOR));
        objects.add(new ObjectSpawnInfo("earth", "sphere", "earth_albedo", 6371f, 1f, GREEN_COLOR));
        objects.add(new ObjectSpawnInfo("moon", "sphere", "moon", 1737.4f, 0.27f, GRAY_COLOR));
        objects.add(new ObjectSpawnInfo("mars", "sphere", "mars", 3389.5f, 0.53f, RED_COLOR));
        objects.add(new ObjectSpawnInfo("jupiter", "sphere", "jupiter", 69911f, 11f, GRAY_COLOR));
        objects.add(new ObjectSpawnInfo("saturn", "sphere", "saturn", 58232f, 2.5f, GRAY_COLOR));
        objects.add(new ObjectSpawnInfo("titan", "sphere", "titan", 0.4f, 0.4f, RED_COLOR));
        objects.add(new ObjectSpawnInfo("uranus", "sphere", "uranus", 4f, 4f, GRAY_COLOR));
        objects.add(new ObjectSpawnInfo("neptune", "sphere", "neptune", 24622f, 3.9f, GRAY_COLOR));
   
        HashMap<String, ModelData> models = new HashMap<String, ModelData>();

        models.put("sphere", OBJLoader.loadOBJModel("sphere", loader));
        models.put("monkey", OBJLoader.loadOBJModel("monkey", loader));

        for (ObjectSpawnInfo objectSpawnInfo : objects) {
            ModelData modelData = models.get(objectSpawnInfo.model);
            ModelTexture tex = new ModelTexture(loader.loadJPGTexture(objectSpawnInfo.texture));

            TexturedModel texModel = new TexturedModel(modelData, tex);

            LineRenderer lineRenderer = new LineRenderer(renderer, camera);
            lineRenderer.setColor(objectSpawnInfo.col);

            Entity e = scene.spawn();
            e.addComponent(texModel);
            e.addComponent(new RayPickerComponent(e.transform()));
            e.addComponent(lineRenderer);
            
            planets.put(objectSpawnInfo.name, e);
            entityToPlanetName.put(e, objectSpawnInfo.name);
            planetRadii.put(objectSpawnInfo.name, objectSpawnInfo.radius);
            planetComfortableRadii.put(objectSpawnInfo.name, objectSpawnInfo.comfortableRadius);

        }
    } 
}
