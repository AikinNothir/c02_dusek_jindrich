
package solid;

import transform.Cubic;
import transform.Point3D;

public class BezierCurve extends Solid {

    public BezierCurve() {

        // Čtyři řídicí body Bézierovy křivky
        Point3D p1 = new Point3D(-1.5, 0, 2);
        Point3D p2 = new Point3D(-0.5, 2, 1.5);
        Point3D p3 = new Point3D(0.5, -2, -1.0);
        Point3D p4 = new Point3D(1.5, 0, -1);

        // Vytvoření kubické Bézierovy křivky
        Cubic bezier = new Cubic(
                Cubic.BEZIER,
                p1, p2, p3, p4
        );

        int segments = 400;

        // Vzorkování křivky
        for (int i = 0; i <= segments; i++) {

            double t = i / (double) segments;

            vertexBuffer.add(bezier.compute(t));
        }

        // Propojení sousedních bodů
        for (int i = 0; i < segments; i++) {
            addEdge(i, i + 1);
        }
    }
}
