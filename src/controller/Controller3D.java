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

import java.awt.Cursor;
import java.awt.Point;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import javax.swing.SwingUtilities;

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

    private static final double MOVE_SPEED = 0.2;
    private static final double MOUSE_SENSITIVITY = 0.005;

    private boolean cameraControlsEnabled = false;
    private Robot robot;
    private Cursor defaultCursor;
    private Cursor invisibleCursor;
    private JButton cameraControlsButton;

    private float angle = 0;

    public Controller3D(Panel panel, Window window) {
        this.panel = panel;
        defaultCursor = panel.getCursor();

        try {
            robot = new Robot();
        } catch (java.awt.AWTException e) {
            System.err.println("Unable to initialize mouse control: " + e.getMessage());
        }

        BufferedImage cursorImage = new BufferedImage(
                16, 16, BufferedImage.TYPE_INT_ARGB
        );

        invisibleCursor = Toolkit.getDefaultToolkit().createCustomCursor(
                cursorImage,
                new Point(0, 0),
                "invisibleCursor"
        );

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
            //if ESC is pressed, controling the camera is set to false otherwise camera
            // is controlled as usual (in previous versions)
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    setCameraControlsEnabled(false);
                    cameraControlsButton.setText("Enable Camera Controls");
                    return;
                }

                if (cameraControlsEnabled) {
                    pressedKeys.add(e.getKeyCode());
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                pressedKeys.remove(e.getKeyCode());
            }
        });

        // Continual camera movement with multiple keys pressed together
        movementTimer = new Timer(16, e -> {
            if(!cameraControlsEnabled) {
                return;
            }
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
                if (cameraControlsEnabled) {
                    panel.requestFocusInWindow();
                    centerMouse();
                }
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

        JLabel viewLabel = new JLabel("Projection:");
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

        //enable/disable button
        cameraControlsButton = new JButton("Enable Camera Controls");

        //camera controlling ON/OFF with swtiching text
        cameraControlsButton.addActionListener(e -> {
            boolean enabled = !cameraControlsEnabled;

            setCameraControlsEnabled(enabled);

            cameraControlsButton.setText(
                    enabled ? "Disable Camera Controls (ESC)" : "Enable Camera Controls"
            );
        });


        toolbar.add(viewLabel);
        toolbar.add(perspectiveButton);
        toolbar.add(orthoButton);
        toolbar.add(objectLabel);
        toolbar.add(objectSelector);
        toolbar.add(cameraControlsButton);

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

    //looking with mouse
    private void handleMouseLook(MouseEvent e) {
        if (!cameraControlsEnabled) {
            return;
        }

        Point center = new Point(
                panel.getWidth() / 2,
                panel.getHeight() / 2
        );

        Point mouse = SwingUtilities.convertPoint(
                e.getComponent(), e.getPoint(), panel
        );

        int deltaX = mouse.x - center.x;
        int deltaY = mouse.y - center.y;

        // ignore mouse movement if cursor is already centered
        if (deltaX == 0 && deltaY == 0) {
            return;
        }

        camera = camera.addAzimuth(-deltaX * MOUSE_SENSITIVITY);
        camera = camera.addZenith(-deltaY * MOUSE_SENSITIVITY);

        renderer.setView(camera.getViewMatrix());
        drawScene();
        centerMouse();
    }

    //sets controling camera to enabled and hides cursor and then keeps it in the middle of the screen
    private void setCameraControlsEnabled(boolean enabled) {
        cameraControlsEnabled = enabled;
        pressedKeys.clear();

        if (enabled) {
            panel.setCursor(invisibleCursor);
            panel.requestFocusInWindow();

            SwingUtilities.invokeLater(() -> {
                if (cameraControlsEnabled) {
                    centerMouse();
                }
            });
        } else {
            panel.setCursor(defaultCursor);
        }
    }

    //calculating center of screen and keeping mouse cursor there
    private void centerMouse() {
        if (robot == null) {
            return;
        }

        Point center = new Point(
                panel.getWidth() / 2,
                panel.getHeight() / 2
        );

        SwingUtilities.convertPointToScreen(center, panel);
        robot.mouseMove(center.x, center.y);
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
