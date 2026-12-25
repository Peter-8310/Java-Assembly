package Peripherals;

import Chip.DisplayDriver;
import Misc.VideoDisplay;
import java.awt.*;
import javax.swing.*;

public class Screen extends JPanel implements VideoDisplay {

    private final DisplayDriver driver;
    private volatile boolean poweredOn = false;

    public Screen(DisplayDriver driver, double scale) {
        this.driver = driver;

        int scaledWidth = (int) (driver.getBufferedImage().getWidth() * scale);
        int scaledHeight = (int) (driver.getBufferedImage().getHeight() * scale);

        setPreferredSize(new Dimension(scaledWidth, scaledHeight));
        setBackground(Color.BLACK);
        setDoubleBuffered(true);
    }

    @Override
    public void addNotify() {
        super.addNotify();
        driver.connectMonitor(this);
    }

    @Override
    public void onFrameReady() {
        if (poweredOn) {
            SwingUtilities.invokeLater(this::repaint);
        }
    }

    @Override
    public void on() {
        poweredOn = true;
        SwingUtilities.invokeLater(() -> {
            Window window = SwingUtilities.getWindowAncestor(this);
            if (window != null) {
                window.setVisible(true);
            }
            repaint();
        });
    }

    @Override
    public void off() {
        poweredOn = false;
        SwingUtilities.invokeLater(() -> {
            Window window = SwingUtilities.getWindowAncestor(this);
            if (window != null) {
                window.setVisible(false);
            }
        });
    }


    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (!poweredOn || driver == null) {
            return;
        }

        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(
            RenderingHints.KEY_INTERPOLATION,
            RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR
        );

        g2d.drawImage(
            driver.getBufferedImage(),
            0, 0,
            getWidth(), getHeight(),
            null
        );
    }
}
