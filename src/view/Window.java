package view;

import javax.swing.*;
import java.awt.*;

public class Window extends JFrame {

    private final Panel panel;
    private final JPanel controlPanelContainer;
    private final CardLayout controlPanelLayout;

    private String activeControlPanel = null;

    public Window(int width, int height) {
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setTitle("Počítačová Grafika - Projekt 2");

        setLayout(new BorderLayout());

        // Create control panel container
        controlPanelLayout = new CardLayout();
        controlPanelContainer = new JPanel(controlPanelLayout);
        controlPanelContainer.setVisible(false);

        add(controlPanelContainer, BorderLayout.SOUTH);

        // Create main drawing panel
        panel = new Panel(width, height);
        add(panel, BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);

        panel.setFocusable(true);
        panel.grabFocus();
    }

    public Panel getPanel() {
        return panel;
    }

    public void setToolbar(JPanel toolbar) {
        add(toolbar, BorderLayout.NORTH);
        revalidate();
        repaint();
    }

    public void setTransformPanel(JPanel transformPanel) {
        controlPanelContainer.add(transformPanel, "transform");
        revalidate();
        repaint();
    }

    public void setCurveControlPanel(JPanel curveControlPanel) {
        controlPanelContainer.add(curveControlPanel, "curve");
        revalidate();
        repaint();
    }

    public void showTransformPanel() {
        if ("transform".equals(activeControlPanel)) {
            hideControlPanels();
            return;
        }

        controlPanelLayout.show(controlPanelContainer, "transform");
        controlPanelContainer.setVisible(true);
        activeControlPanel = "transform";

        revalidate();
        repaint();
    }

    public boolean isCurveControlPanelActive() {
        return "curve".equals(activeControlPanel);
    }

    public void showCurveControlPanel() {
        if ("curve".equals(activeControlPanel)) {
            hideControlPanels();
            return;
        }

        controlPanelLayout.show(controlPanelContainer, "curve");
        controlPanelContainer.setVisible(true);
        activeControlPanel = "curve";

        revalidate();
        repaint();
    }

    public void hideControlPanels() {
        controlPanelContainer.setVisible(false);
        activeControlPanel = null;

        revalidate();
        repaint();
    }
}