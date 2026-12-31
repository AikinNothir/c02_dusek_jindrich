package solid;

import transform.Col;
import transform.Point3D;

public class AxisY extends Solid {
    public AxisY() {
        vertexBuffer.add(new Point3D(0, -10, 0));
        vertexBuffer.add(new Point3D(0, 10, 0));

        indexBuffer.add(0);
        indexBuffer.add(1);

        color = new Col(0x00ff00);
    }
}
