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

    private Point3D[] clipLine(Point3D a, Point3D b) {

        double tMin = 0;
        double tMax = 1;

        double[] fa = {
                a.getX() + a.getW(), // Left
                a.getW() - a.getX(), // Right
                a.getY() + a.getW(), // Bottom
                a.getW() - a.getY(), // Top
                a.getZ(),            // Near
                a.getW() - a.getZ()  // Far
        };

        double[] fb = {
                b.getX() + b.getW(),
                b.getW() - b.getX(),
                b.getY() + b.getW(),
                b.getW() - b.getY(),
                b.getZ(),
                b.getW() - b.getZ()
        };

        for (int i = 0; i < 6; i++) {

            if (fa[i] < 0 && fb[i] < 0) {
                return null;
            }

            if (fa[i] < 0 || fb[i] < 0) {

                double t = fa[i] / (fa[i] - fb[i]);

                if (fa[i] < 0) {
                    tMin = Math.max(tMin, t);
                } else {
                    tMax = Math.min(tMax, t);
                }
            }
        }

        if (tMin > tMax) {
            return null;
        }

        Point3D clippedA = interpolate(a, b, tMin);
        Point3D clippedB = interpolate(a, b, tMax);

        return new Point3D[]{clippedA, clippedB};
    }

    public void render(Solid solid) {
        render(solid, true);
    }

    public void render(Solid solid, boolean useModel) {
        lineRasterizer.setColor(solid.getColor());

        for (int i = 0; i < solid.getIndexBuffer().size() - 1; i += 2) {
            int indexA = solid.getIndexBuffer().get(i);
            int indexB = solid.getIndexBuffer().get(i + 1);

            Point3D pointA = solid.getVertexBuffer().get(indexA);
            Point3D pointB = solid.getVertexBuffer().get(indexB);

            // Model space -> world space
            if (useModel) {
                pointA = pointA.mul(solid.getModel());
                pointB = pointB.mul(solid.getModel());
            }

            // World space -> view space
            pointA = pointA.mul(view);
            pointB = pointB.mul(view);

            // View space -> clip space
            pointA = pointA.mul(proj);
            pointB = pointB.mul(proj);

            // MVP
//            pointA = pointA.mul(solid.getModel()).mul(view).mul(proj);
//            pointB = pointB.mul(solid.getModel()).mul(view).mul(proj);

            // Clipping
            Point3D[] clippedLine = clipLine(pointA, pointB);

            if (clippedLine == null) {
                continue;
            }

            pointA = clippedLine[0];
            pointB = clippedLine[1];

            // Dehomogenization
            Vec3D vecA = pointA.dehomog().orElseThrow();
            Vec3D vecB = pointB.dehomog().orElseThrow();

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

    private Point3D interpolate(Point3D a, Point3D b, double t) {
        return a.mul(1 - t).add(b.mul(t));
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
