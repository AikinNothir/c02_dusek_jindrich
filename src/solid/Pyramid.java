package solid;

import transform.Point3D;

public class Pyramid extends Solid {
    public Pyramid() {
        vertexBuffer.add(new Point3D(0, 0 ,0));
        vertexBuffer.add(new Point3D(1, 0 ,0));
        vertexBuffer.add(new Point3D(1, 1 ,0));
        vertexBuffer.add(new Point3D(0, 1 ,0));
        vertexBuffer.add(new Point3D(0.5, 0.5 ,1));
    }

}
