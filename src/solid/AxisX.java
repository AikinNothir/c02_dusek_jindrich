package solid;

import transform.Col;
import transform.Point3D;

public class AxisX extends Solid {
    public AxisX() {
        vertexBuffer.add(new Point3D(0, 0, 0));
        vertexBuffer.add(new Point3D(1, 0, 0));

        indexBuffer.add(0);
        indexBuffer.add(1);

        color = new Col(0xff0000);
    }
}
