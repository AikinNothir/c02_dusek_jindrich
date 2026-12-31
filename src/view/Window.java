package view;

import javax.swing.*;
import java.awt.*;

public class Window extends JFrame {

    private final Panel panel;

    public Window(int width, int height) {
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setTitle("Počítačová Grafika - Projekt 2");

        setLayout(new BorderLayout());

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
        add(transformPanel, BorderLayout.SOUTH);
        revalidate();
        repaint();
    }

    public void setCurveControlPanel(JPanel curveControlPanel) {
        add(curveControlPanel, BorderLayout.SOUTH);
        revalidate();
        repaint();
    }
}
