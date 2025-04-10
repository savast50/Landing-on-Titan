package project1_2.engine.render;

import org.joml.Vector4f;

import project1_2.engine.entities.Component;
import project1_2.engine.textures.ModelTexture;

public class TexturedModel extends Component {
    private ModelData modelData;
    private ModelTexture texture;
    private Vector4f color;


    public TexturedModel(ModelData modelData, ModelTexture texture){
        this.modelData = modelData;
        this.texture = texture;
        this.color = new Vector4f(1);
    }
    public TexturedModel(ModelData modelData, ModelTexture texture, Vector4f color){
        this.modelData = modelData;
        this.texture = texture;
        this.color = color;
    }
    public ModelData getModelData(){
        return modelData;
    }
    public ModelTexture getTexture(){
        return texture;
    }
    public Vector4f getColor(){
        return color;
    }
}
