package project1_2.visualization;

import org.joml.Vector3f;
import org.joml.Vector4f;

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

public class VisualizationApp extends App{
    Entity earth;
    Entity mars;
    
    public VisualizationApp(){
        super("Solar system", 1280, 720);
    }
    @Override
    public void start() {
        Scene scene = super.scene();
        Loader loader = super.loader();

		ModelData data = OBJLoader.loadOBJModel("sphere", loader);
		ModelTexture earthTexture = new ModelTexture(loader.loadJPGTexture("earth_albedo"));

		ModelTexture marsTexture = new ModelTexture(loader.loadJPGTexture("mars"));
		TexturedModel marsTexturedModel = new TexturedModel(data, marsTexture);
		mars = scene.spawn();
		mars.addComponent(marsTexturedModel);
		mars.transform().setTranslation(0,0,-5);
        
		TexturedModel earthTexturedModel = new TexturedModel(data, earthTexture, new Vector4f(1f, 1f, 1f, 0.5f));
		earth = scene.spawn();
		earth.addComponent(earthTexturedModel);
		earth.transform().setTranslation(0,0,0);


		Entity cam = scene.spawn();
		cam.addComponent(new Camera());
        cam.addComponent(new CameraMove());
        cam.transform().setTranslation(0,0,5);

        super.ui().setImguiLayer(new ImGuiTest());
    }

    @Override
    public void update() {
        earth.transform().rotate(Time.getDelta() * 5f, new Vector3f(0,1f,0));
        mars.transform().rotate(Time.getDelta() * 5f, new Vector3f(0,1f,0));
    }

    @Override
    public void stop() {
    }
    public static void main(String[] args){
        VisualizationApp app = new VisualizationApp();
        app.run();
    } 
}
