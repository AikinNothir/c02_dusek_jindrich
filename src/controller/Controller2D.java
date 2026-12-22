package controller;


import model.Line;
import model.Point2D;
import model.Polygon;
import rasterize.LineRasterizer;
import rasterize.LineRasterizerGraphics;
import rasterize.LineRasterizerTrivial;
import rasterize.PolygonRasterizer;
import view.Panel;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class Controller2D {
    private final Panel panel;

    // Rasterizers
    private LineRasterizer lineRasterizer;
    private PolygonRasterizer polygonRasterizer;

    private Line lineFixed, lineFromCenter;
    private Polygon polygon;

    public Controller2D(Panel panel) {
        this.panel = panel;

        lineRasterizer = new LineRasterizerGraphics(panel.getRaster());
//        lineRasterizer = new LineRasterizerTrivial(panel.getRaster());
        polygonRasterizer = new PolygonRasterizer(lineRasterizer);

        lineFixed = new Line(50, 50, 200 ,200);
        polygon = new Polygon();

        initListeners();
        drawScene();
    }

    private void initListeners() {
        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                polygon.addPoint(new Point2D(e.getX(), e.getY()));
                drawScene();
            }
        });

        panel.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                int centerX = panel.getRaster().getWidth()/2;
                int centerY = panel.getRaster().getHeight()/2;

//                panel.getRaster().clear();
//                lineRasterizer.rasterize(centerX, centerY, e.getX(), e.getY());
//                panel.repaint();
            }
        });
    }

    private void drawScene() {
        panel.getRaster().clear();

        lineRasterizer.rasterize(lineFixed.getX1(), lineFixed.getY1(), lineFixed.getX2(), lineFixed.getY2());
        polygonRasterizer.rasterize(polygon);

        panel.repaint();
    }
}
