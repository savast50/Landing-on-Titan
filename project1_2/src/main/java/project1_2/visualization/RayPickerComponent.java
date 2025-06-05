package project1_2.visualization;

import project1_2.engine.entities.Component;
import project1_2.engine.entities.Transform;

public class RayPickerComponent extends Component{
    public Transform tf;
    public RayPickerComponent(Transform tf){
        this.tf = tf;
    }
}
