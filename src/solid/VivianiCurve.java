
package solid;

import transform.Point3D;

public class VivianiCurve extends Solid {

    public VivianiCurve() {

        double a = 1.0;
        int segments = 600;

        double start = 0;
        double end = 4 * Math.PI;

        for (int i = 0; i <= segments; i++) {

            double t = start + (end - start)
                    * i / segments;

            double x = a * (1 + Math.cos(t));
            double y = a * Math.sin(t);
            double z = 2 * a * Math.sin(t / 2);

            vertexBuffer.add(new Point3D(x, y, z));
        }

        for (int i = 0; i < segments; i++) {
            addEdge(i, i + 1);
        }
    }
}
