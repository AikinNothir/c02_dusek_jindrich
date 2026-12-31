package solid;

import transform.Point3D;

public class Pyramid extends Solid {
    public Pyramid() {
        vertexBuffer.add(new Point3D(0, 0 ,0));
        vertexBuffer.add(new Point3D(1, 0 ,0));
        vertexBuffer.add(new Point3D(1, 1 ,0));
        vertexBuffer.add(new Point3D(0, 1 ,0));
        vertexBuffer.add(new Point3D(0.5, 0.5 ,1));

        addEdge(0,1);
        addEdge(1,2);
        addEdge(2,3);
        addEdge(3,0);
        addEdge(0,4);
        addEdge(1,4);
        addEdge(2,4);
        addEdge(3,4);
    }

}
