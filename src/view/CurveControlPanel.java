
package view;

import solid.EditableCubicCurve;
import transform.Point3D;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;

public class CurveControlPanel extends JPanel {

    private static final int SCALE = 100;
    private static final int MIN_VALUE = -500;
    private static final int MAX_VALUE = 500;

    private final JComboBox<String> controlPointSelector;

    private final JSlider xSlider;
    private final JSlider ySlider;
    private final JSlider zSlider;

    private final JLabel xValue;
    private final JLabel yValue;
    private final JLabel zValue;

    private EditableCubicCurve curve;

    private boolean updating = false;
    private Runnable onControlPointChanged = () -> {};

    public CurveControlPanel() {

        setLayout(new BorderLayout(8, 4));
        setBorder(new TitledBorder("Curve Control Points"));

        JPanel pointPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT)
        );

        pointPanel.add(new JLabel("Control point:"));

        controlPointSelector = new JComboBox<>();
        pointPanel.add(controlPointSelector);

        add(pointPanel, BorderLayout.NORTH);

        JPanel sliders = new JPanel(
                new GridLayout(3, 3, 8, 4)
        );

        xSlider = createSlider();
        ySlider = createSlider();
        zSlider = createSlider();

        xValue = new JLabel("0.00");
        yValue = new JLabel("0.00");
        zValue = new JLabel("0.00");

        addSliderRow(sliders, "X", xSlider, xValue);
        addSliderRow(sliders, "Y", ySlider, yValue);
        addSliderRow(sliders, "Z", zSlider, zValue);

        add(sliders, BorderLayout.CENTER);

        controlPointSelector.addActionListener(
                e -> loadSelectedPoint()
        );

        xSlider.addChangeListener(e -> updateSelectedPoint());
        ySlider.addChangeListener(e -> updateSelectedPoint());
        zSlider.addChangeListener(e -> updateSelectedPoint());

        setPanelEnabled(false);
    }

    private JSlider createSlider() {
        return new JSlider(
                JSlider.HORIZONTAL,
                MIN_VALUE,
                MAX_VALUE,
                0
        );
    }

    private void addSliderRow(
            JPanel parent,
            String axis,
            JSlider slider,
            JLabel valueLabel
    ) {
        parent.add(new JLabel(axis));
        parent.add(slider);
        parent.add(valueLabel);
    }

    public void setCurve(EditableCubicCurve curve) {

        this.curve = curve;
        updating = true;

        controlPointSelector.removeAllItems();

        if (curve != null) {

            for (String name : curve.getControlPointNames()) {
                controlPointSelector.addItem(name);
            }

            setPanelEnabled(true);
            controlPointSelector.setSelectedIndex(0);

        } else {
            setPanelEnabled(false);
        }

        updating = false;
        loadSelectedPoint();
    }

    public void setOnControlPointChanged(Runnable callback) {
        onControlPointChanged =
                callback != null ? callback : () -> {};
    }

    private void loadSelectedPoint() {

        if (curve == null ||
                controlPointSelector.getSelectedIndex() < 0) {
            return;
        }

        int index = controlPointSelector.getSelectedIndex();

        Point3D point = curve.getControlPoints()[index];

        updating = true;

        xSlider.setValue(toSliderValue(point.getX()));
        ySlider.setValue(toSliderValue(point.getY()));
        zSlider.setValue(toSliderValue(point.getZ()));

        updateValueLabels();

        updating = false;
    }

    private void updateSelectedPoint() {

        updateValueLabels();

        if (updating ||
                curve == null ||
                controlPointSelector.getSelectedIndex() < 0) {
            return;
        }

        int index = controlPointSelector.getSelectedIndex();

        Point3D oldPoint = curve.getControlPoints()[index];

        curve.setControlPoint(
                index,
                new Point3D(
                        xSlider.getValue() / (double) SCALE,
                        ySlider.getValue() / (double) SCALE,
                        zSlider.getValue() / (double) SCALE,
                        oldPoint.getW()
                )
        );

        onControlPointChanged.run();
    }

    private int toSliderValue(double value) {
        int result = (int) Math.round(value * SCALE);

        return Math.max(
                MIN_VALUE,
                Math.min(MAX_VALUE, result)
        );
    }

    private void updateValueLabels() {

        xValue.setText(String.format(
                "%.2f", xSlider.getValue() / 100.0
        ));

        yValue.setText(String.format(
                "%.2f", ySlider.getValue() / 100.0
        ));

        zValue.setText(String.format(
                "%.2f", zSlider.getValue() / 100.0
        ));
    }

    private void setPanelEnabled(boolean enabled) {

        controlPointSelector.setEnabled(enabled);

        xSlider.setEnabled(enabled);
        ySlider.setEnabled(enabled);
        zSlider.setEnabled(enabled);
    }
}
