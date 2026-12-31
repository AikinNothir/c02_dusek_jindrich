
package solid;

import transform.Cubic;
import transform.Point3D;

public class CoonsCurve extends Solid {

    public CoonsCurve() {

        // Four control points
        Point3D p1 = new Point3D(-1.5, -1, -1);
        Point3D p2 = new Point3D(-0.5, 0.2, 0);
        Point3D p3 = new Point3D(0.5, 1.5, 0);
        Point3D p4 = new Point3D(1.5, -1, 1);

        Cubic coons = new Cubic(
                Cubic.COONS,
                p1, p2, p3, p4
        );

        int segments = 400;

        // Sample the curve
        for (int i = 0; i <= segments; i++) {
            double t = i / (double) segments;
            vertexBuffer.add(coons.compute(t));
        }

        // Connect neighbouring points
        for (int i = 0; i < segments; i++) {
            addEdge(i, i + 1);
        }
    }
}
