package solid;

import transform.Col;
import transform.Point3D;

public class AxisZ extends Solid {
    public AxisZ() {
        vertexBuffer.add(new Point3D(0, 0, -10));
        vertexBuffer.add(new Point3D(0, 0, 10));

        indexBuffer.add(0);
        indexBuffer.add(1);

        color = new Col(0x0000ff);
    }
}
