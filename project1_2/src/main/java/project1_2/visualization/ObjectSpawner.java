package project1_2.visualization;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import project1_2.engine.Loader;
import project1_2.engine.OBJLoader;
import project1_2.engine.entities.Entity;
import project1_2.engine.entities.Scene;
import project1_2.engine.render.ModelData;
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
        public ObjectSpawnInfo(String name, String model, String texture, float radius, float comfortableRadius){
            this.name = name;
            this.model = model;
            this.texture = texture;
            this.radius = radius;
            this.comfortableRadius = comfortableRadius;
        }
    }

    public void spawnObjects(Scene scene, Loader loader){
        List<ObjectSpawnInfo> objects = new ArrayList<>();
        
        objects.add(new ObjectSpawnInfo("probe", "monkey", "neptune", 1000f, 0.5f));
        objects.add(new ObjectSpawnInfo("sun", "sphere", "sun", 696340f, 4f));
        objects.add(new ObjectSpawnInfo("mercury", "sphere", "mercury", 2439.7f, 0.38f));
        objects.add(new ObjectSpawnInfo("venus", "sphere", "venus_surface", 6051.8f, 0.95f));
        objects.add(new ObjectSpawnInfo("earth", "sphere", "earth_albedo", 6371f, 1f));
        objects.add(new ObjectSpawnInfo("moon", "sphere", "moon", 1737.4f, 0.27f));
        objects.add(new ObjectSpawnInfo("mars", "sphere", "mars", 3389.5f, 0.53f));
        objects.add(new ObjectSpawnInfo("jupiter", "sphere", "jupiter", 69911f, 11f));
        objects.add(new ObjectSpawnInfo("saturn", "sphere", "saturn", 58232f, 2.5f));
        objects.add(new ObjectSpawnInfo("titan", "sphere", "titan", 0.4f, 0.4f));
        objects.add(new ObjectSpawnInfo("uranus", "sphere", "uranus", 4f, 4f));
        objects.add(new ObjectSpawnInfo("neptune", "sphere", "neptune", 24622f, 3.9f));
   
        HashMap<String, ModelData> models = new HashMap<String, ModelData>();

        models.put("sphere", OBJLoader.loadOBJModel("sphere", loader));
        models.put("monkey", OBJLoader.loadOBJModel("monkey", loader));

        for (ObjectSpawnInfo objectSpawnInfo : objects) {
            ModelData modelData = models.get(objectSpawnInfo.model);
            ModelTexture tex = new ModelTexture(loader.loadJPGTexture(objectSpawnInfo.texture));

            TexturedModel texModel = new TexturedModel(modelData, tex);

            Entity e = scene.spawn();
            e.addComponent(texModel);
            e.addComponent(new RayPickerComponent(e.transform()));
            
            planets.put(objectSpawnInfo.name, e);
            entityToPlanetName.put(e, objectSpawnInfo.name);
            planetRadii.put(objectSpawnInfo.name, objectSpawnInfo.radius);
            planetComfortableRadii.put(objectSpawnInfo.name, objectSpawnInfo.comfortableRadius);

        }
    } 
}
