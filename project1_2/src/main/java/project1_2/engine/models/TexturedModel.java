package project1_2.engine.models;

import project1_2.engine.entities.Component;
import project1_2.engine.textures.ModelTexture;

public class TexturedModel extends Component {
    private ModelData modelData;
    private ModelTexture texture;

    public TexturedModel(ModelData modelData, ModelTexture texture){
        this.modelData = modelData;
        this.texture = texture;
    }
    public ModelData getModelData(){
        return modelData;
    }
    public ModelTexture getTexture(){
        return texture;
    }
}
