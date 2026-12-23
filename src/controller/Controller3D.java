package controller;

import rasterize.LineRasterizer;
import rasterize.LineRasterizerGraphics;
import renderer.Renderer;
import solid.*;
import transform.*;
import view.Panel;
import javax.swing.JComboBox;
import javax.swing.JLabel;

import java.awt.event.*;
import java.util.HashSet;
import java.util.Set;
import javax.swing.Timer;
import javax.swing.JButton;
import javax.swing.JPanel;
import java.awt.FlowLayout;
import view.Window;

public class Controller3D {
    private final Panel panel;
    private LineRasterizer lineRasterizer;

    private Camera camera;
    private Mat4 proj;

    private Renderer renderer;
    private Solid axisX, axisY, axisZ, arrow;
    private Solid d20, cube, torusKnot, bezierCurve;
    private Solid selectedSolid;

    private final Set<Integer> pressedKeys = new HashSet<>();
    private Timer movementTimer;
    private int lastMouseX;
    private int lastMouseY;
    private boolean mouseInitialized = false;

    private static final double MOVE_SPEED = 0.2;
    private static final double MOUSE_SENSITIVITY = 0.005;

    private float angle = 0;

    public Controller3D(Panel panel, Window window) {
        this.panel = panel;
        this.lineRasterizer = new LineRasterizerGraphics(panel.getRaster());

        this.camera = new Camera()
                .withPosition(new Vec3D(0.25, -1.5, 1))
                .withAzimuth(Math.toRadians(90))
                .withZenith(Math.toRadians(-22))
                .withFirstPerson(true);

        this.proj = new Mat4PerspRH(
                Math.toRadians(90),
                panel.getRaster().getHeight() / (double) panel.getRaster().getWidth(),
                0.01,
                100
        );

        renderer = new Renderer(
                panel.getRaster().getWidth(),
                panel.getRaster().getHeight(),
                lineRasterizer,
                camera.getViewMatrix(),
                proj
        );

        axisX = new AxisX();
        axisY = new AxisY();
        axisZ = new AxisZ();
        arrow = new Arrow();
        cube = new Cube();
        d20 = new D20();
        torusKnot = new TorusKnot();
        bezierCurve = new BezierCurve();
        selectedSolid = cube;

        cube.setModel(
                new Mat4RotX(Math.toRadians(25))
                    .mul(new Mat4RotY(Math.toRadians(35)))
                    .mul(new Mat4Transl(-2, 0, 0))
        );

        d20.setModel(
                new Mat4RotZ(Math.toRadians(30))
                    .mul(new Mat4Scale(0.4))
                    .mul(new Mat4Transl(2, 0, 0))
        );
        torusKnot.setModel(new Mat4Scale(0.2).mul(new Mat4Transl(4,0,0)));
        bezierCurve.setModel(
                new Mat4RotX(Math.toRadians(90))
                    .mul(new Mat4RotY(Math.toRadians(90))
                    .mul(new Mat4Transl(6,0,0))));

        initListeners();
        window.setToolbar(createToolbar());
        drawScene();
    }

    private void initListeners() {
        panel.setFocusable(true);

        panel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                int key = e.getKeyCode();

                // Adding pressed keys to
                pressedKeys.add(key);
            }

            @Override
            public void keyReleased(KeyEvent e) {
                pressedKeys.remove(e.getKeyCode());
            }
        });

        // Continual camera movement with multiple keys pressed together
        movementTimer = new Timer(16, e -> {
            boolean moved = false;

            if (pressedKeys.contains(KeyEvent.VK_W)) {
                camera = camera.forward(MOVE_SPEED);
                moved = true;
            }

            if (pressedKeys.contains(KeyEvent.VK_S)) {
                camera = camera.backward(MOVE_SPEED);
                moved = true;
            }

            if (pressedKeys.contains(KeyEvent.VK_A)) {
                camera = camera.left(MOVE_SPEED);
                moved = true;
            }

            if (pressedKeys.contains(KeyEvent.VK_D)) {
                camera = camera.right(MOVE_SPEED);
                moved = true;
            }

            if (pressedKeys.contains(KeyEvent.VK_SHIFT)) {
                camera = camera.up(MOVE_SPEED);
                moved = true;
            }

            if (pressedKeys.contains(KeyEvent.VK_CONTROL)) {
                camera = camera.down(MOVE_SPEED);
                moved = true;
            }

            if (pressedKeys.contains(KeyEvent.VK_Q)) {
                camera = camera.addAzimuth(0.03);
                moved = true;
            }

            if (pressedKeys.contains(KeyEvent.VK_E)) {
                camera = camera.addAzimuth(-0.03);
                moved = true;
            }

            if (moved) {
                renderer.setView(camera.getViewMatrix());
                drawScene();
            }
        });

        movementTimer.start();

        // Camera mouse control
        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                panel.requestFocusInWindow();

                lastMouseX = e.getX();
                lastMouseY = e.getY();
                mouseInitialized = true;
            }
        });

        panel.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                handleMouseLook(e);
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                handleMouseLook(e);
            }
        });
    }

    private JPanel createToolbar() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JLabel viewLabel = new JLabel("Type of view:");
        JButton perspectiveButton = new JButton("Perspective");
        JButton orthoButton = new JButton("Orthographic");

        JLabel objectLabel = new JLabel("Selected object:");

        String[] objects = {
                "Cube",
                "D20",
                "Torus Knot",
                "Bezier Curve"
        };

        JComboBox<String> objectSelector = new JComboBox<>(objects);

        objectSelector.addActionListener(e -> {
            String selectedObject = (String) objectSelector.getSelectedItem();

            switch (selectedObject) {
                case "Cube":
                    selectedSolid = cube;
                    break;

                case "D20":
                    selectedSolid = d20;
                    break;

                case "Torus Knot":
                    selectedSolid = torusKnot;
                    break;

                case "Bezier Curve":
                    selectedSolid = bezierCurve;
                    break;
            }

            panel.requestFocusInWindow();
        });

        perspectiveButton.addActionListener(e -> {
            setPerspectiveProjection();
            panel.requestFocusInWindow();
        });

        orthoButton.addActionListener(e -> {
            setOrthographicProjection();
            panel.requestFocusInWindow();
        });

        toolbar.add(viewLabel);
        toolbar.add(perspectiveButton);
        toolbar.add(orthoButton);
        toolbar.add(objectLabel);
        toolbar.add(objectSelector);

        return toolbar;
    }

    private void setPerspectiveProjection() {
        double aspectRatio = panel.getRaster().getHeight()
                / (double) panel.getRaster().getWidth();

        proj = new Mat4PerspRH(
                Math.toRadians(90),
                aspectRatio,
                0.01,
                100
        );

        renderer.setProj(proj);
        drawScene();
    }

    private void setOrthographicProjection() {
        double aspectRatio = panel.getRaster().getWidth()
                / (double) panel.getRaster().getHeight();

        double height = 8.0;
        double width = height * aspectRatio;

        proj = new Mat4OrthoRH(
                width,
                height,
                0.01,
                100
        );

        renderer.setProj(proj);
        drawScene();
    }

    private void handleMouseLook(MouseEvent e) {
        if (!mouseInitialized) {
            lastMouseX = e.getX();
            lastMouseY = e.getY();
            mouseInitialized = true;
            return;
        }

        int deltaX = e.getX() - lastMouseX;
        int deltaY = e.getY() - lastMouseY;

        lastMouseX = e.getX();
        lastMouseY = e.getY();

        camera = camera.addAzimuth(-deltaX * MOUSE_SENSITIVITY);
        camera = camera.addZenith(-deltaY * MOUSE_SENSITIVITY);

        renderer.setView(camera.getViewMatrix());
        drawScene();
    }

    private void drawScene() {
        panel.getRaster().clear();

        renderer.render(axisX);
        renderer.render(axisY);
        renderer.render(axisZ);
        renderer.render(arrow);
        renderer.render(cube);
        renderer.render(d20);
        renderer.render(torusKnot);
        renderer.render(bezierCurve);

        panel.repaint();
    }
}
