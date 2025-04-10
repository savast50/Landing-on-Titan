package project1_2.engine.render;

public class ModelData {
    private int vaoID;
    private int vertexCount;

    public ModelData(int vaoID, int vertexCount){
        this.vaoID = vaoID;
        this.vertexCount = vertexCount;
    }
    public int getVaoID(){
        return vaoID;
    }
    public int getVertexCount(){
        return vertexCount;
    }
}
