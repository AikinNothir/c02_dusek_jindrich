
package solid;

import transform.Point3D;

public class ConicalSpiral extends Solid {

    public ConicalSpiral() {

        double r0 = 0.1;
        double k = 0.08;
        double h = 0.5;

        int segments = 600;

        double start = 0;
        double end = 8 * Math.PI;

        for (int i = 0; i <= segments; i++) {

            double t = start + (end - start)
                    * i / segments;

            double r = r0 + k * t;

            double x = r * Math.cos(t);
            double y = r * Math.sin(t);
            double z = h * r;

            vertexBuffer.add(new Point3D(x, y, z));
        }

        for (int i = 0; i < segments; i++) {
            addEdge(i, i + 1);
        }
    }
}
