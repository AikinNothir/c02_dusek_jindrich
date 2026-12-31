package controller;

import rasterize.LineRasterizer;
import rasterize.LineRasterizerGraphics;
import renderer.Renderer;
import solid.*;
import transform.*;
import view.*;
import view.Panel;
import view.Window;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class Controller3D {
    private final Panel panel;
    private final Window window;
    private final LineRasterizer lineRasterizer;

    private Camera camera;
    private Mat4 proj;

    private final Renderer renderer;
    private final Solid axisX;
    private final Solid axisY;
    private final Solid axisZ;
    private final Solid cube;
    private final Solid pyramid;
    private final Solid d20;
    private final Solid torusKnot;
    private final Solid bezierCurve;
    private final Solid coonsCurve;
    private final Solid fergusonCurve;
    private final Solid vivianiCurve;
    private final Solid conicalSpiral;
    private final Solid butterflyCurve;
    private Solid selectedSolid;
    private final Map<Solid, TransformState> transformStates = new HashMap<>();

    private final Set<Integer> pressedKeys = new HashSet<>();
    private Timer movementTimer;

    private static final double MOVE_SPEED = 0.2;
    private static final double MOUSE_SENSITIVITY = 0.005;

    private boolean cameraControlsEnabled = false;
    private Robot robot;
    private final Cursor defaultCursor;
    private final Cursor invisibleCursor;
    private JButton cameraControlsButton;
    private final TransformPanel transformPanel;
    private final CurveControlPanel curveControlPanel;
    private Toolbar toolbar;

    private Timer circleAnimationTimer;

    private double circleAngle = 0;
    private final double circleRadius = 2.0;
    private final double circleSpeed = 1.5; // radians per second

    private Solid animatedSolid;
    private TransformState animatedTransform;

    private double originalX;
    private double originalY;
    private double originalZ;

    private long lastAnimationTime;

    private final float angle = 0;

    // Initializes the controller, camera, renderer, scene objects and UI components.
    public Controller3D(Panel panel, Window window) {
        this.panel = panel;
        this.window = window;
        defaultCursor = panel.getCursor();

        try {
            robot = new Robot();
        } catch (java.awt.AWTException e) {
            System.err.println("Unable to initialize mouse control: " + e.getMessage());
        }

        BufferedImage cursorImage = new BufferedImage(
                16, 16, BufferedImage.TYPE_INT_ARGB
        );

        // Initialize the camera with its starting position and viewing direction.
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

        // Create all 3D objects and curves used in the scene.
        axisX = new AxisX();
        axisY = new AxisY();
        axisZ = new AxisZ();
        cube = new Cube();
        pyramid = new Pyramid();
        d20 = new D20();
        torusKnot = new TorusKnot();
        bezierCurve = new BezierCurve();
        coonsCurve = new CoonsCurve();
        fergusonCurve = new FergusonCurve();
        vivianiCurve = new VivianiCurve();
        conicalSpiral = new ConicalSpiral();
        butterflyCurve = new ButterflyCurve();
        selectedSolid = cube;

        // Register initial transformations for each object.
        registerTransform(cube,
                -2, 0, 0,
                25, 35, 0,
                1, 1, 1
        );

        registerTransform(pyramid,
                -4, 0, 0,
                0, 0, 0,
                1, 1, 1
        );

        registerTransform(d20,
                2, 0, 0,
                0, 0, 30,
                0.4, 0.4, 0.4
        );

        registerTransform(torusKnot,
                4, 0, 0,
                0, 0, 0,
                0.2, 0.2, 0.2
        );

        registerTransform(bezierCurve,
                6, 0, 0,
                90, 90, 0,
                1, 1, 1
        );

        registerTransform(coonsCurve,
                8, 0, 0,
                90, 90, 0,
                1, 1, 1
        );

        registerTransform(fergusonCurve,
                10, 0, 0,
                90, 90, 0,
                1, 1, 1
        );

        registerTransform(butterflyCurve,
                2, 2, 4,
                90, 90, 0,
                1, 1, 1
        );

        registerTransform(conicalSpiral,
                -3, 2, 4,
                0, 0, 0,
                1, 1, 1
        );

        registerTransform(vivianiCurve,
                6, 2, 4,
                0, 0, 0,
                1, 1, 1
        );

        initListeners();

        // Create transformation panel
        transformPanel = new TransformPanel();
        transformPanel.setVisible(false);
        window.setTransformPanel(transformPanel);

        // Create curve control panel
        curveControlPanel = new CurveControlPanel();
        curveControlPanel.setVisible(false);

        curveControlPanel.setOnControlPointChanged(this::drawScene);

        window.setCurveControlPanel(curveControlPanel);

        // Create toolbar
        toolbar = createToolbar();
        window.setToolbar(toolbar);

        // Connect transformation controls
        initTransformPanelListeners();
        updateTransformPanel();

        drawScene();
    }

    // Initialize keyboard and mouse listeners for camera control.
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
            if (!cameraControlsEnabled) {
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

    // Create toolbar and connect UI controls to their actions.
    private Toolbar createToolbar() {
        toolbar = new Toolbar();

        // Object selection
        toolbar.getObjectSelector().addActionListener(e -> {
            String selectedObject =
                    (String) toolbar.getObjectSelector().getSelectedItem();

            // Select object
            switch (selectedObject) {
                case "Cube":
                    selectedSolid = cube;
                    break;
                case "Pyramid":
                    selectedSolid = pyramid;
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
                case "Coons Curve":
                    selectedSolid = coonsCurve;
                    break;
                case "Ferguson Curve":
                    selectedSolid = fergusonCurve;
                    break;
                case "Butterfly Curve":
                    selectedSolid = butterflyCurve;
                    break;
                case "Conical Spiral":
                    selectedSolid = conicalSpiral;
                    break;
                case "Viviani Curve":
                    selectedSolid = vivianiCurve;
                    break;
            }

            // Check whether selected object is a cubic curve
            boolean cubicSelected = isCubicCurveSelected();

            toolbar.getCurveControlsButton().setVisible(cubicSelected);

            // Show curve editing controls only when an editable cubic curve is selected.
            if (cubicSelected) {

                curveControlPanel.setCurve(
                        (EditableCubicCurve) selectedSolid
                );

            } else {

                if (window.isCurveControlPanelActive()) {
                    window.hideControlPanels();
                }

                curveControlPanel.setCurve(null);
            }

            updateSelectedColor();
            updateTransformPanel();
            drawScene();

            panel.requestFocusInWindow();
        });

        // Projection controls
        toolbar.getPerspectiveButton().addActionListener(e -> {
            setPerspectiveProjection();
            panel.requestFocusInWindow();
        });

        toolbar.getOrthoButton().addActionListener(e -> {
            setOrthographicProjection();
            panel.requestFocusInWindow();
        });

        // Camera controls
        cameraControlsButton = toolbar.getCameraControlsButton();

        cameraControlsButton.addActionListener(e -> {
            boolean enabled = !cameraControlsEnabled;

            setCameraControlsEnabled(enabled);

            cameraControlsButton.setText(
                    enabled
                            ? "Disable Camera Controls (ESC)"
                            : "Enable Camera Controls"
            );
        });

        // Transformation panel visibility
        toolbar.getTransformationsButton().addActionListener(e -> {
            window.showTransformPanel();
        });

        // Curve control panel visibility
        toolbar.getCurveControlsButton().addActionListener(e -> {
            if (isCubicCurveSelected()) {
                window.showCurveControlPanel();
            }
        });

        toolbar.getAnimateCircleButton().addActionListener(e -> {
            startCircleAnimation();
            toolbar.getAnimateCircleButton().setEnabled(false);
            toolbar.getStopAnimationButton().setEnabled(true);
        });

        toolbar.getStopAnimationButton().addActionListener(e -> {
            stopCircleAnimation(true);

            toolbar.getAnimateCircleButton().setEnabled(true);
            toolbar.getStopAnimationButton().setEnabled(false);
        });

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

        renderer.render(cube);
        renderer.render(pyramid);
        renderer.render(d20);
        renderer.render(torusKnot);
        renderer.render(bezierCurve);
        renderer.render(coonsCurve);
        renderer.render(fergusonCurve);
        renderer.render(butterflyCurve);
        renderer.render(conicalSpiral);
        renderer.render(vivianiCurve);

        renderer.render(axisX, false);
        renderer.render(axisY, false);
        renderer.render(axisZ, false);

        panel.repaint();
    }

    private void updateSelectedColor() {

        cube.setColor(new Col(0xffffff));
        pyramid.setColor(new Col(0xffffff));
        d20.setColor(new Col(0xffffff));
        torusKnot.setColor(new Col(0xffffff));
        bezierCurve.setColor(new Col(0xffffff));
        coonsCurve.setColor(new Col(0xffffff));
        fergusonCurve.setColor(new Col(0xffffff));
        vivianiCurve.setColor(new Col(0xffffff));
        conicalSpiral.setColor(new Col(0xffffff));
        butterflyCurve.setColor(new Col(0xffffff));

        selectedSolid.setColor(new Col(0xffff00));
    }

    private void registerTransform(
            Solid solid,
            double x, double y, double z,
            double rotationX, double rotationY, double rotationZ,
            double scaleX, double scaleY, double scaleZ
    ) {
        TransformState state = new TransformState(
                x, y, z,
                rotationX, rotationY, rotationZ,
                scaleX, scaleY, scaleZ
        );

        transformStates.put(solid, state);
        solid.setModel(state.toMatrix());
    }

    private TransformState getSelectedTransform() {
        return transformStates.get(selectedSolid);
    }

    private void applySelectedTransform() {
        TransformState state = getSelectedTransform();

        if (state == null) {
            return;
        }

        selectedSolid.setModel(state.toMatrix());
        drawScene();
    }

    private void initTransformPanelListeners() {

        transformPanel.getTranslationX().addChangeListener(e -> updateSelectedTransform());
        transformPanel.getTranslationY().addChangeListener(e -> updateSelectedTransform());
        transformPanel.getTranslationZ().addChangeListener(e -> updateSelectedTransform());

        transformPanel.getRotationX().addChangeListener(e -> updateSelectedTransform());
        transformPanel.getRotationY().addChangeListener(e -> updateSelectedTransform());
        transformPanel.getRotationZ().addChangeListener(e -> updateSelectedTransform());

        transformPanel.getScalingX().addChangeListener(e -> updateSelectedTransform());
        transformPanel.getScalingY().addChangeListener(e -> updateSelectedTransform());
        transformPanel.getScalingZ().addChangeListener(e -> updateSelectedTransform());
    }

    private void updateSelectedTransform() {
        if (transformPanel.isUpdating()) {
            return;
        }

        TransformState state = getSelectedTransform();

        if (state == null) {
            return;
        }

        // Read translation values
        double x = transformPanel.getTranslationX().getValue() / 100.0;
        double y = transformPanel.getTranslationY().getValue() / 100.0;
        double z = transformPanel.getTranslationZ().getValue() / 100.0;

        // Read rotation values
        double rotationX = transformPanel.getRotationX().getValue();
        double rotationY = transformPanel.getRotationY().getValue();
        double rotationZ = transformPanel.getRotationZ().getValue();

        // Read scale values
        double scaleX = transformPanel.getScalingX().getValue() / 100.0;
        double scaleY = transformPanel.getScalingY().getValue() / 100.0;
        double scaleZ = transformPanel.getScalingZ().getValue() / 100.0;

        // Update transformation state
        state.setTranslation(x, y, z);
        state.setRotation(rotationX, rotationY, rotationZ);
        state.setScaling(scaleX, scaleY, scaleZ);

        applySelectedTransform();
    }

    private void updateTransformPanel() {
        TransformState state = getSelectedTransform();

        if (state == null) {
            return;
        }

        transformPanel.setTransformValues(
                state.getX(),
                state.getY(),
                state.getZ(),
                state.getRotationX(),
                state.getRotationY(),
                state.getRotationZ(),
                state.getScaleX(),
                state.getScaleY(),
                state.getScaleZ()
        );
    }

    // is CubicCurve selected?
    private boolean isCubicCurveSelected() {
        return selectedSolid == bezierCurve
                || selectedSolid == coonsCurve
                || selectedSolid == fergusonCurve;
    }

    // animation

    private void startCircleAnimation() {

        if (circleAnimationTimer != null && circleAnimationTimer.isRunning()) {
            return;
        }

        animatedSolid = selectedSolid;
        animatedTransform = transformStates.get(animatedSolid);

        if (animatedTransform == null) {
            return;
        }

        // Save original position
        originalX = animatedTransform.getX();
        originalY = animatedTransform.getY();
        originalZ = animatedTransform.getZ();

        circleAngle = 0;
        lastAnimationTime = System.nanoTime();

        circleAnimationTimer = new Timer(16, e -> updateCircleAnimation());
        circleAnimationTimer.start();
    }

    private void updateCircleAnimation() {

        long currentTime = System.nanoTime();

        double deltaTime = (currentTime - lastAnimationTime) / 1_000_000_000.0;
        lastAnimationTime = currentTime;

        circleAngle += circleSpeed * deltaTime;

        // Calculate new position
        double x = originalX + circleRadius * Math.cos(circleAngle);
        double z = originalZ + circleRadius * Math.sin(circleAngle);

        animatedTransform.setTranslation(x, originalY, z);

        animatedSolid.setModel(animatedTransform.toMatrix());

        drawScene();

        // One complete circle
        if (circleAngle >= 2 * Math.PI) {
            stopCircleAnimation(true);
        }
    }

    private void stopCircleAnimation(boolean resetPosition) {

        if (circleAnimationTimer != null) {
            circleAnimationTimer.stop();
        }

        if (resetPosition && animatedTransform != null) {
            animatedTransform.setTranslation(
                    originalX,
                    originalY,
                    originalZ
            );

            animatedSolid.setModel(animatedTransform.toMatrix());
            drawScene();
        }

        animatedSolid = null;
        animatedTransform = null;

        if (toolbar != null) {
            toolbar.getAnimateCircleButton().setEnabled(true);
            toolbar.getStopAnimationButton().setEnabled(false);
        }
    }
}
