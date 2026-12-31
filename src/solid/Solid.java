package solid;

import transform.Col;
import transform.Mat4;
import transform.Mat4Identity;
import transform.Point3D;

import java.util.ArrayList;
import java.util.List;

public abstract class Solid {
    protected List<Point3D> vertexBuffer = new ArrayList<>();
    protected List<Integer> indexBuffer = new ArrayList<>();

    protected Mat4 model = new Mat4Identity();
    protected Col color = new Col(0xffffff);

    public List<Point3D> getVertexBuffer() {
        return vertexBuffer;
    }

    public List<Integer> getIndexBuffer() {
        return indexBuffer;
    }

    public Mat4 getModel() {
        return model;
    }

    public void setModel(Mat4 model) {
        this.model = model;
    }

    public Col getColor() {
        return color;
    }

    public void setColor(Col color) { this.color = color; }

    protected void addEdge(int a, int b) {
        indexBuffer.add(a);
        indexBuffer.add(b);
    }
}
