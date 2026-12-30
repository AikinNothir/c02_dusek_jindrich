package view;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;

public class TransformPanel extends JPanel {

    private final JSlider translationX;
    private final JSlider translationY;
    private final JSlider translationZ;

    private final JSlider rotationX;
    private final JSlider rotationY;
    private final JSlider rotationZ;

    private final JLabel translationXValue;
    private final JLabel translationYValue;
    private final JLabel translationZValue;

    private final JLabel rotationXValue;
    private final JLabel rotationYValue;
    private final JLabel rotationZValue;

    private final JSlider scalingX;
    private final JSlider scalingY;
    private final JSlider scalingZ;

    private final JLabel scalingXValue;
    private final JLabel scalingYValue;
    private final JLabel scalingZValue;

    private boolean updating = false;

    public TransformPanel() {
        setLayout(new GridLayout(9, 3, 8, 4));
        setBorder(new TitledBorder("Object Transformations"));

        // Translation
        translationX = createSlider(-1000, 1000, 0);
        translationY = createSlider(-1000, 1000, 0);
        translationZ = createSlider(-1000, 1000, 0);

        // Rotation
        rotationX = createSlider(-180, 180, 0);
        rotationY = createSlider(-180, 180, 0);
        rotationZ = createSlider(-180, 180, 0);

        // Scaling
        scalingX = createSlider(10, 300, 100);
        scalingY = createSlider(10, 300, 100);
        scalingZ = createSlider(10, 300, 100);

        translationXValue = new JLabel("0.00");
        translationYValue = new JLabel("0.00");
        translationZValue = new JLabel("0.00");

        rotationXValue = new JLabel("0°");
        rotationYValue = new JLabel("0°");
        rotationZValue = new JLabel("0°");

        scalingXValue = new JLabel("1.00");
        scalingYValue = new JLabel("1.00");
        scalingZValue = new JLabel("1.00");

        addSliderRow("Translation X", translationX, translationXValue, "translation");
        addSliderRow("Translation Y", translationY, translationYValue, "translation");
        addSliderRow("Translation Z", translationZ, translationZValue, "translation");

        addSliderRow("Rotation X", rotationX, rotationXValue, "rotation");
        addSliderRow("Rotation Y", rotationY, rotationYValue, "rotation");
        addSliderRow("Rotation Z", rotationZ, rotationZValue, "rotation");

        addSliderRow("Scaling X", scalingX, scalingXValue, "scaling");
        addSliderRow("Scaling Y", scalingY, scalingYValue, "scaling");
        addSliderRow("Scaling Z", scalingZ, scalingZValue, "scaling");
    }

    private JSlider createSlider(int min, int max, int initialValue) {
        return new JSlider(JSlider.HORIZONTAL, min, max, initialValue);
    }

    private void addSliderRow(
            String name,
            JSlider slider,
            JLabel valueLabel,
            String type
    ) {
        add(new JLabel(name));
        add(slider);
        add(valueLabel);

        slider.addChangeListener(e -> {
            if (type.equals("translation") || type.equals("scaling")) {
                valueLabel.setText(
                        String.format("%.2f", slider.getValue() / 100.0)
                );
            } else {
                valueLabel.setText(slider.getValue() + "°");
            }
        });
    }

    public void setTransformValues(
            double x, double y, double z,
            double rotationX, double rotationY, double rotationZ,
            double scaleX, double scaleY, double scaleZ
    ) {
        updating = true;

        translationX.setValue((int) Math.round(x * 100));
        translationY.setValue((int) Math.round(y * 100));
        translationZ.setValue((int) Math.round(z * 100));

        this.rotationX.setValue((int) Math.round(rotationX));
        this.rotationY.setValue((int) Math.round(rotationY));
        this.rotationZ.setValue((int) Math.round(rotationZ));

        scalingX.setValue((int) Math.round(scaleX * 100));
        scalingY.setValue((int) Math.round(scaleY * 100));
        scalingZ.setValue((int) Math.round(scaleZ * 100));

        scalingX.setValue((int) Math.round(scaleX * 100));
        scalingY.setValue((int) Math.round(scaleY * 100));
        scalingZ.setValue((int) Math.round(scaleZ * 100));

        updating = false;

        updateValueLabels();
    }

    private void updateValueLabels() {
        translationXValue.setText(String.format("%.2f", translationX.getValue() / 100.0));
        translationYValue.setText(String.format("%.2f", translationY.getValue() / 100.0));
        translationZValue.setText(String.format("%.2f", translationZ.getValue() / 100.0));

        rotationXValue.setText(rotationX.getValue() + "°");
        rotationYValue.setText(rotationY.getValue() + "°");
        rotationZValue.setText(rotationZ.getValue() + "°");

        scalingXValue.setText(String.format("%.2f", scalingX.getValue() / 100.0));
        scalingYValue.setText(String.format("%.2f", scalingY.getValue() / 100.0));
        scalingZValue.setText(String.format("%.2f", scalingZ.getValue() / 100.0));
    }

    public boolean isUpdating() {
        return updating;
    }

    public JSlider getTranslationX() {
        return translationX;
    }

    public JSlider getTranslationY() {
        return translationY;
    }

    public JSlider getTranslationZ() {
        return translationZ;
    }

    public JSlider getRotationX() {
        return rotationX;
    }

    public JSlider getRotationY() {
        return rotationY;
    }

    public JSlider getRotationZ() {
        return rotationZ;
    }

    public JSlider getScalingX() { return scalingX; }

    public JSlider getScalingY() { return scalingY; }

    public JSlider getScalingZ() { return scalingZ; }
}