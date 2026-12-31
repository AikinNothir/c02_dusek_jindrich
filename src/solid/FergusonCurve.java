package solid;

import transform.Cubic;
import transform.Point3D;

public class FergusonCurve extends Solid {

    public FergusonCurve() {

        // End points of the curve
        Point3D p1 = new Point3D(-1.5, 0, 2);
        Point3D p2 = new Point3D(1.5, 0, 0);

        // Tangent vectors at the end points
        Point3D t1 = new Point3D(0, 4, 0, 0);
        Point3D t2 = new Point3D(0, -3, 0, 0);

        Cubic ferguson = new Cubic(
                Cubic.FERGUSON,
                p1, p2, t1, t2
        );

        int segments = 400;

        // Sample the curve
        for (int i = 0; i <= segments; i++) {
            double t = i / (double) segments;
            vertexBuffer.add(ferguson.compute(t));
        }

        // Connect neighbouring points
        for (int i = 0; i < segments; i++) {
            addEdge(i, i + 1);
        }
    }
}
