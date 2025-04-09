package project1_2.engine.entities;

public class Component {
    Entity parentEntity;
    
    public void setEntity(Entity entity){
        this.parentEntity = entity;
    }
    public Entity getParentEntity(){
        return parentEntity;
    }
    public void onAdded(){}
    public void onRemoved(){}
    public void update(){}
}
