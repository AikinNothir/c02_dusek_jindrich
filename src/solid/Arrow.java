package solid;

import transform.Col;
import transform.Point3D;

public class Arrow extends Solid{

    public Arrow() {
        // Naplnit vertex buffer - <-1;1>
        // v0
        vertexBuffer.add(new Point3D(0, 0, 0));
        // v1
        vertexBuffer.add(new Point3D(0.8, 0, 0));
        // v2
        vertexBuffer.add(new Point3D(0.8, -0.25, 0));
        // v3
        vertexBuffer.add(new Point3D(1, 0, 0));
        // v4
        vertexBuffer.add(new Point3D(0.8, 0.25, 0));

        // Naplnit index buffer
        indexBuffer.add(0);
        indexBuffer.add(1);

        indexBuffer.add(4);
        indexBuffer.add(2);

        indexBuffer.add(3);
        indexBuffer.add(2);

        indexBuffer.add(4);
        indexBuffer.add(3);

        color = new Col(0xffff00);
    }
}
