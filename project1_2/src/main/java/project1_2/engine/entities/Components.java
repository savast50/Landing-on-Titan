package project1_2.engine.entities;

import java.util.HashMap;
import java.util.Map;

public class Components {
    private Map<Class<? extends Component>, Component> components = new HashMap<>();
    public <T extends Component> void addComponent(T component){
        components.put(component.getClass(), component);
    }
    public<T extends Component> T getComponent(Class<T> componentClass){
        Component component = components.get(componentClass);
        if (componentClass.isInstance(component)){
            return componentClass.cast(component);
        }
        else{
            return null;
        }
    }
    protected void update(){
        for (Component component:components.values()){
            component.update();
        }
    }
    protected void onDestroy(){
        for (Component component:components.values()){
            component.onRemoved();
        }
    }
}
