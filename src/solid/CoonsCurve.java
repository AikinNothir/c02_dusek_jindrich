
package solid;

import transform.Cubic;
import transform.Point3D;

public class CoonsCurve extends Solid implements EditableCubicCurve {

    private final Point3D[] controlPoints = {
            new Point3D(-1.5, -1, -1),
            new Point3D(-0.5, 0.2, 0),
            new Point3D(0.5, 1.5, 0),
            new Point3D(1.5, -1, 1)
    };

    private static final int SEGMENTS = 400;

    public CoonsCurve() {
        rebuildCurve();
    }

    private void rebuildCurve() {
        vertexBuffer.clear();
        indexBuffer.clear();

        Cubic coons = new Cubic(
                Cubic.COONS,
                controlPoints[0],
                controlPoints[1],
                controlPoints[2],
                controlPoints[3]
        );

        for (int i = 0; i <= SEGMENTS; i++) {
            double t = i / (double) SEGMENTS;
            vertexBuffer.add(coons.compute(t));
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
        return new String[]{"P1", "P2", "P3", "P4"};
    }

    @Override
    public void setControlPoint(int index, Point3D point) {
        if (index < 0 || index >= controlPoints.length) {
            throw new IndexOutOfBoundsException();
        }

        controlPoints[index] = point;
        rebuildCurve();
    }
}
