package project1_2.engine.entities;

import project1_2.engine.render.TexturedModel;

public class Entity {
    private Scene scene;
    private int id;

    private Components components = new Components();

    public Entity(Scene scene, int id){
        this.scene = scene;
        this.id = id;
        components.addComponent(new Transform());
    }
    public Scene getScene(){
        return this.scene;
    }
    public int getID(){
        return this.id;
    }
    public Transform transform(){
        return this.getComponent(Transform.class);
    }
    public void addComponent(Component component){
        component.setEntity(this);
        this.components.addComponent(component);
        component.onAdded();
    }
    public TexturedModel getTexturedModel(){
        return (TexturedModel)this.components.getComponent(TexturedModel.class);
    }
    public<T extends Component> T getComponent(Class<T> c){
        return this.components.getComponent(c);
    }
    public<T extends Component> boolean hasComponent(Class<T> c){
        return getComponent(c) != null;
    }

    protected void update(){
        this.components.update();
    }
    protected void destroy(){
        this.components.onDestroy();
    }
}
