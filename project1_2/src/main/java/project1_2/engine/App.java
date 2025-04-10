package project1_2.engine;

import project1_2.engine.entities.Scene;
import project1_2.engine.render.Renderer;
import project1_2.engine.shaders.StaticShader;
import project1_2.engine.ui.UI;

public abstract class App {
    private Loader loader;
    private StaticShader shader;
    private Renderer renderer;
    private UI ui;
    private Scene scene;

    public App(String windowTitle, int width, int height){
		WindowManager.createWindow(windowTitle, width, height);

		loader = new Loader();
		shader = new StaticShader();
		renderer = new Renderer(shader);
        ui = new UI();
        
		scene = new Scene();
    }
    public void run(){
        this.start();
        ui.start();
		while(!WindowManager.shouldClose()){
            Time.update();
            scene.update();
            this.update();

			renderer.prepare();
			shader.start();
			scene.render(renderer, shader);
			shader.stop();

            ui.update();
			WindowManager.updateWindow();
		}
		shader.cleanup();
		loader.cleanup();
        ui.cleanup();
        this.stop();
    }
    public Scene scene(){
        return this.scene;
    }
    public Loader loader(){
        return this.loader;
    }
    public UI ui(){
        return this.ui;
    }
    public abstract void start();
    public abstract void update();
    public abstract void stop();
}
