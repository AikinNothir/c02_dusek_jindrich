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

    private boolean updating = false;

    public TransformPanel() {
        setLayout(new GridLayout(6, 3, 8, 4));
        setBorder(new TitledBorder("Object Transformations"));

        translationX = createSlider(-1000, 1000);
        translationY = createSlider(-1000, 1000);
        translationZ = createSlider(-1000, 1000);

        rotationX = createSlider(-180, 180);
        rotationY = createSlider(-180, 180);
        rotationZ = createSlider(-180, 180);

        translationXValue = new JLabel("0.00");
        translationYValue = new JLabel("0.00");
        translationZValue = new JLabel("0.00");

        rotationXValue = new JLabel("0°");
        rotationYValue = new JLabel("0°");
        rotationZValue = new JLabel("0°");

        addSliderRow("Translation X", translationX, translationXValue, true);
        addSliderRow("Translation Y", translationY, translationYValue, true);
        addSliderRow("Translation Z", translationZ, translationZValue, true);

        addSliderRow("Rotation X", rotationX, rotationXValue, false);
        addSliderRow("Rotation Y", rotationY, rotationYValue, false);
        addSliderRow("Rotation Z", rotationZ, rotationZValue, false);
    }

    private JSlider createSlider(int min, int max) {
        JSlider slider = new JSlider(min, max, 0);
        slider.setMajorTickSpacing((max - min) / 4);
        slider.setPaintTicks(true);
        return slider;
    }

    private void addSliderRow(
            String name,
            JSlider slider,
            JLabel valueLabel,
            boolean translation
    ) {
        add(new JLabel(name));
        add(slider);
        add(valueLabel);

        slider.addChangeListener(e -> {
            if (translation) {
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
            double rotationX, double rotationY, double rotationZ
    ) {
        updating = true;

        translationX.setValue((int) Math.round(x * 100));
        translationY.setValue((int) Math.round(y * 100));
        translationZ.setValue((int) Math.round(z * 100));

        this.rotationX.setValue((int) Math.round(rotationX));
        this.rotationY.setValue((int) Math.round(rotationY));
        this.rotationZ.setValue((int) Math.round(rotationZ));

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
}