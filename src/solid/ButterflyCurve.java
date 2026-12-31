
package solid;

import transform.Point3D;

public class ButterflyCurve extends Solid {

    public ButterflyCurve() {

        int segments = 1200;

        double start = 0;
        double end = 24 * Math.PI;

        for (int i = 0; i <= segments; i++) {

            double t = start + (end - start)
                    * i / segments;

            double r = Math.exp(Math.cos(t))
                    - 2 * Math.cos(4 * t)
                    + Math.pow(Math.sin(t / 12), 5);

            double x = Math.sin(t) * r;
            double y = Math.cos(t) * r;
            double z = 0.3 * Math.sin(2 * t);

            vertexBuffer.add(new Point3D(x, y, z));
        }

        for (int i = 0; i < segments; i++) {
            addEdge(i, i + 1);
        }
    }
}
