package solid;

import transform.Point3D;

public class Cube extends Solid{
    public Cube(){
        vertexBuffer.add(new Point3D(2, 0 ,0));
        vertexBuffer.add(new Point3D(3, 0 ,0));
        vertexBuffer.add(new Point3D(3, 1 ,0));
        vertexBuffer.add(new Point3D(2, 1 ,0));
        vertexBuffer.add(new Point3D(2, 0 ,1));
        vertexBuffer.add(new Point3D(3, 0 ,1));
        vertexBuffer.add(new Point3D(3, 1 ,1));
        vertexBuffer.add(new Point3D(2, 1 ,1));

        indexBuffer.add(0);
        indexBuffer.add(1);
        indexBuffer.add(1);
        indexBuffer.add(2);
        indexBuffer.add(2);
        indexBuffer.add(3);
        indexBuffer.add(3);
        indexBuffer.add(0);

        indexBuffer.add(4);
        indexBuffer.add(5);
        indexBuffer.add(5);
        indexBuffer.add(6);
        indexBuffer.add(6);
        indexBuffer.add(7);
        indexBuffer.add(7);
        indexBuffer.add(4);

        indexBuffer.add(0);
        indexBuffer.add(4);
        indexBuffer.add(1);
        indexBuffer.add(5);
        indexBuffer.add(2);
        indexBuffer.add(6);
        indexBuffer.add(3);
        indexBuffer.add(7);

    }


}
