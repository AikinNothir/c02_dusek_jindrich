package solid;

import transform.Point3D;

public interface EditableCubicCurve {

    Point3D[] getControlPoints();

    String[] getControlPointNames();

    void setControlPoint(int index, Point3D point);
}
