package rasterize;

import model.Point2D;
import model.Polygon;

public class PolygonRasterizer {
    private LineRasterizer lineRasterizer;

    public PolygonRasterizer(LineRasterizer lineRasterizer) {
        this.lineRasterizer = lineRasterizer;
    }

    public void setLineRasterizer(LineRasterizer lineRasterizer) {
        this.lineRasterizer = lineRasterizer;
    }

    public void rasterize(Polygon polygon) {
        if(polygon.getSize() < 3) return;

        for(int i = 0; i < polygon.getSize() - 1; i++) {
            int indexA = i;
            int indexB = i + 1;

            Point2D pointA = polygon.getPoint(indexA);
            Point2D pointB = polygon.getPoint(indexB);

            lineRasterizer.rasterize(pointA.getX(),  pointA.getY(), pointB.getX(), pointB.getY());
        }
    }
}
