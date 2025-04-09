package project1_2.visualization;

import org.joml.Vector3f;

import project1_2.engine.App;
import project1_2.engine.Loader;
import project1_2.engine.OBJLoader;
import project1_2.engine.Time;
import project1_2.engine.entities.Camera;
import project1_2.engine.entities.Entity;
import project1_2.engine.entities.Scene;
import project1_2.engine.models.ModelData;
import project1_2.engine.models.TexturedModel;
import project1_2.engine.textures.ModelTexture;

public class VisualizationApp extends App{
    Entity earth;
    
    public VisualizationApp(){
        super("Solar system", 1280, 720);
    }
    @Override
    public void start() {
        Scene scene = super.scene();
        Loader loader = super.loader();

		ModelData data = OBJLoader.loadOBJModel("sphere", loader);
		ModelTexture texture = new ModelTexture(loader.loadJPGTexture("earth_albedo"));
		TexturedModel texturedModel = new TexturedModel(data, texture);
		earth = scene.spawn();
		earth.addComponent(texturedModel);
		earth.transform().setTranslation(0,0,-1);

		Entity cam = scene.spawn();
		cam.addComponent(new Camera());
        cam.addComponent(new CameraMove());
        cam.transform().setTranslation(0,0,5);
    }

    @Override
    public void update() {
        earth.transform().rotate(Time.getDelta(), new Vector3f(0,1f,0));
    }

    @Override
    public void stop() {
        System.out.println("Stopped!");
    }
    public static void main(String[] args){
        VisualizationApp app = new VisualizationApp();
        app.run();
    } 
}
