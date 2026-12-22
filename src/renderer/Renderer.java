package renderer;

import rasterize.LineRasterizer;
import solid.Solid;
import transform.Mat4;
import transform.Point3D;
import transform.Vec3D;

public class Renderer {
    private int width;
    private int height;
    private LineRasterizer lineRasterizer;

    private static final int LEFT   = 1;
    private static final int RIGHT  = 2;
    private static final int BOTTOM = 4;
    private static final int TOP    = 8;
    private static final int NEAR   = 16;
    private static final int FAR    = 32;

    private Mat4 view;
    private Mat4 proj;

    public Renderer(int width, int height, LineRasterizer lineRasterizer, Mat4 view, Mat4 proj) {
        this.width = width;
        this.height = height;
        this.lineRasterizer = lineRasterizer;
        this.view = view;
        this.proj = proj;
    }

    private int getOutCode(Point3D point) {
        int code = 0;

        double x = point.getX();
        double y = point.getY();
        double z = point.getZ();
        double w = point.getW();

        if (x < -w) {
            code |= LEFT;
        }
        if (x > w) {
            code |= RIGHT;
        }
        if (y < -w) {
            code |= BOTTOM;
        }
        if (y > w) {
            code |= TOP;
        }
        if (z < 0) {
            code |= NEAR;
        }
        if (z > w) {
            code |= FAR;
        }

        return code;
    }

    public void render(Solid solid) {
        lineRasterizer.setColor(solid.getColor());
        for (int i = 0; i < solid.getIndexBuffer().size() - 1; i += 2) {
            int indexA = solid.getIndexBuffer().get(i);
            int indexB = solid.getIndexBuffer().get(i + 1);

            Point3D pointA = solid.getVertexBuffer().get(indexA);
            Point3D pointB = solid.getVertexBuffer().get(indexB);

            // Model space -> world space
            pointA = pointA.mul(solid.getModel());
            pointB = pointB.mul(solid.getModel());
            // World space -> view space
            pointA = pointA.mul(view);
            pointB = pointB.mul(view);
            // View space -> clip space
            pointA = pointA.mul(proj);
            pointB = pointB.mul(proj);

            // MVP
//            pointA = pointA.mul(solid.getModel()).mul(view).mul(proj);
//            pointB = pointB.mul(solid.getModel()).mul(view).mul(proj);

            // Quick clipping
            int codeA = getOutCode(pointA);
            int codeB = getOutCode(pointB);

            if ((codeA & codeB) != 0) {
                continue;
            }

            // Dehomogenization
            Vec3D vecA = pointA.mul(1 / pointA.getW()).ignoreW();
            Vec3D vecB = pointB.mul(1 / pointB.getW()).ignoreW();

            // Transformace do okna obrazovky
            vecA = transformToWindow(vecA);
            vecB = transformToWindow(vecB);

            lineRasterizer.rasterize(
                    (int) Math.round(vecA.getX()),
                    (int) Math.round(vecA.getY()),
                    (int) Math.round(vecB.getX()),
                    (int) Math.round(vecB.getY())
            );
        }
    }

    public Vec3D transformToWindow(Vec3D vec) {
        return vec.mul(new Vec3D(1, -1, 1))
                .add(new Vec3D(1, 1, 0))
                .mul(new Vec3D((width - 1) / 2.d, (height - 1) / 2.d, 1));
    }

    public void setLineRasterizer(LineRasterizer lineRasterizer) {
        this.lineRasterizer = lineRasterizer;
    }

    public void setView(Mat4 view) {
        this.view = view;
    }

    public void setProj(Mat4 proj) {
        this.proj = proj;
    }
}
