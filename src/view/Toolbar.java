package view;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.FlowLayout;

public class Toolbar extends JPanel {

    private final JButton perspectiveButton;
    private final JButton orthoButton;
    private final JButton cameraControlsButton;
    private final JButton transformationsButton;
    private final JButton curveControlsButton;
    private final JButton animateCircleButton;
    private final JButton stopAnimationButton;

    private final JComboBox<String> objectSelector;

    public Toolbar() {
        setLayout(new FlowLayout(FlowLayout.LEFT));

        // Projection controls
        add(new JLabel("Projection:"));

        perspectiveButton = new JButton("Perspective");
        orthoButton = new JButton("Orthographic");

        add(perspectiveButton);
        add(orthoButton);

        // Object selection
        add(new JLabel("Selected object:"));

        String[] objects = {
                "Cube",
                "Pyramid",
                "D20",
                "Torus Knot",
                "Bezier Curve",
                "Coons Curve",
                "Ferguson Curve",
                "Butterfly Curve",
                "Conical Spiral",
                "Viviani Curve"
        };

        objectSelector = new JComboBox<>(objects);
        add(objectSelector);

        // Camera controls
        cameraControlsButton = new JButton("Enable Camera Controls");
        add(cameraControlsButton);

        transformationsButton = new JButton("Transformations");
        add(transformationsButton);

        curveControlsButton = new JButton("Curve Controls");
        curveControlsButton.setVisible(false);
        add(curveControlsButton);

        animateCircleButton = new JButton("Do a Circle!");
        add(animateCircleButton);

        stopAnimationButton = new JButton("Stop Animation");
        stopAnimationButton.setEnabled(false);
        add(stopAnimationButton);
    }

    public JButton getPerspectiveButton() {
        return perspectiveButton;
    }

    public JButton getOrthoButton() {
        return orthoButton;
    }

    public JButton getCameraControlsButton() {
        return cameraControlsButton;
    }

    public JComboBox<String> getObjectSelector() {
        return objectSelector;
    }

    public JButton getTransformationsButton() {
        return transformationsButton;
    }

    public JButton getCurveControlsButton() { return curveControlsButton; }

    public JButton getAnimateCircleButton() { return animateCircleButton; }

    public JButton getStopAnimationButton() { return stopAnimationButton; }
}