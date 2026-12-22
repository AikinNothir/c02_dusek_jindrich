package solid;

import transform.Point3D;

public class TorusKnot extends Solid {

    public TorusKnot() {

        double R = 1.5;
        double r = 1;

        int p = 7;
        int q = 5;

        int segments = 2200;

        for (int i = 0; i < segments; i++) {

            double t = 2 * Math.PI * i / segments;

            double x = (R + r * Math.cos(q * t)) * Math.cos(p * t);
            double y = (R + r * Math.cos(q * t)) * Math.sin(p * t);
            double z = r * Math.sin(q * t);

            vertexBuffer.add(new Point3D(x, y, z));
        }

        for (int i = 0; i < segments; i++) {
            addEdge(i, (i + 1) % segments);
        }
    }
}