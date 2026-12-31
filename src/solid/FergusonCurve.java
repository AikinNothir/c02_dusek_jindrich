
package solid;

import transform.Cubic;
import transform.Point3D;

public class FergusonCurve extends Solid implements EditableCubicCurve {

    private final Point3D[] controlPoints = {
            new Point3D(-1.5, 0, 2),
            new Point3D(1.5, 0, 0),
            new Point3D(0, 4, 0, 0),
            new Point3D(0, -3, 0, 0)
    };

    private static final int SEGMENTS = 400;

    public FergusonCurve() {
        rebuildCurve();
    }

    private void rebuildCurve() {
        vertexBuffer.clear();
        indexBuffer.clear();

        Cubic ferguson = new Cubic(
                Cubic.FERGUSON,
                controlPoints[0],
                controlPoints[1],
                controlPoints[2],
                controlPoints[3]
        );

        for (int i = 0; i <= SEGMENTS; i++) {
            double t = i / (double) SEGMENTS;
            vertexBuffer.add(ferguson.compute(t));
        }

        for (int i = 0; i < SEGMENTS; i++) {
            addEdge(i, i + 1);
        }
    }

    @Override
    public Point3D[] getControlPoints() {
        return controlPoints.clone();
    }

    @Override
    public String[] getControlPointNames() {
        return new String[]{
                "P1 (start)",
                "P2 (end)",
                "T1 (tangent)",
                "T2 (tangent)"
        };
    }

    @Override
    public void setControlPoint(int index, Point3D point) {
        if (index < 0 || index >= controlPoints.length) {
            throw new IndexOutOfBoundsException();
        }

        double w = index >= 2 ? 0 : 1;

        controlPoints[index] = new Point3D(
                point.getX(),
                point.getY(),
                point.getZ(),
                w
        );

        rebuildCurve();
    }
}
