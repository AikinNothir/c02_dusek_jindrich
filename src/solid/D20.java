package solid;

import transform.Point3D;

public class D20 extends Solid {
    public D20() {

        double phi = ( 1 + Math.sqrt(5)) / 2;
        vertexBuffer.add(new Point3D(0, 1, phi));           //0
        vertexBuffer.add(new Point3D(0, -1, phi));          //1
        vertexBuffer.add(new Point3D(0, 1, -phi));          //2
        vertexBuffer.add(new Point3D(0, -1, -phi));         //3

        vertexBuffer.add(new Point3D(1, phi,0));            //4
        vertexBuffer.add(new Point3D(-1, phi, 0));          //5
        vertexBuffer.add(new Point3D(1, -phi, 0));          //6
        vertexBuffer.add(new Point3D(-1, -phi, 0));         //7

        vertexBuffer.add(new Point3D(phi, 0, 1 ));          //8
        vertexBuffer.add(new Point3D(phi, 0, -1 ));         //9
        vertexBuffer.add(new Point3D(-phi, 0, 1 ));         //10
        vertexBuffer.add(new Point3D(-phi, 0, -1 ));        //11

        addEdge(0,1);
        addEdge(0,4);
        addEdge(0,5);
        addEdge(0,8);
        addEdge(0,10);
        addEdge(1,6);
        addEdge(1,7);
        addEdge(1,8);
        addEdge(1,10);
        addEdge(2,3);
        addEdge(2,4);
        addEdge(2,5);
        addEdge(2,9);
        addEdge(2,11);
        addEdge(3, 6);
        addEdge(3, 7);
        addEdge(3, 9);
        addEdge(3, 11);
        addEdge(4, 5);
        addEdge(4, 8);
        addEdge(4, 9);
        addEdge(5, 10);
        addEdge(5, 11);
        addEdge(6, 7);
        addEdge(6, 8);
        addEdge(6, 9);
        addEdge(7, 10);
        addEdge(7, 11);
        addEdge(8, 9);
        addEdge(10, 11);
    }
}
