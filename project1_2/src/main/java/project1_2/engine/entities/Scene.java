package project1_2.engine.entities;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.Queue;

import project1_2.engine.render.Renderer;
import project1_2.engine.render.TexturedModel;
import project1_2.engine.shaders.StaticShader;

public class Scene {
    private Map<Integer, Entity> entities = new HashMap<>();
    private Queue<Integer> freeIds = new ArrayDeque<>();
    private int idCounter = 0;
    private int cameraEntityID = -1;

    public Entity spawn(){
        int id = newID();
        Entity entity = new Entity(this, id);
        entities.put(id, entity);
        return entity;
    }
    int newID(){
        int id;
        if (!freeIds.isEmpty()) {
            id = freeIds.poll();
        } else {
            if (idCounter == Integer.MAX_VALUE) {
                throw new RuntimeException("You've reached the maximum number of entities...");
            }
            id = idCounter++;
        }
        return id;
    }
    public Entity getEntity(int id){
        return entities.get(id);
    }
    public void update(){
        for(Entity entity:entities.values()){
            entity.update();
        }
    }
    public void destroy(Entity entity){
        int id = entity.getID();
        entities.remove(id);
        freeIds.add(id);
    }
    public void render(Renderer renderer, StaticShader shader){
        Camera cam = getCamera();
        if (cam == null){
            return;
        }
        shader.loadViewMatrix(cam.getViewMatrix());

        for(Entity entity:entities.values()){
            if (entity.hasComponent(TexturedModel.class)){
                renderer.render(entity, shader);
            }
        }
    }
    protected void cameraAdded(Entity entity){
        cameraEntityID = entity.getID();
    }
    protected void cameraRemoved(){
        cameraEntityID = -1;
    }
    public Camera getCamera(){
        if (cameraEntityID == -1){
            return null;
        }
        else{
            Entity entity = entities.get(cameraEntityID);
            return entity.getComponent(Camera.class);
        }
    }
}
