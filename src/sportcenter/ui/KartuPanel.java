package sportcenter.ui;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JPanel;

/** Panel putih membulat dengan garis tepi tipis. */
public class KartuPanel extends JPanel {

    private final int radius;

    public KartuPanel(LayoutManager layout) {
        this(layout, 10);
    }

    public KartuPanel(LayoutManager layout, int radius) {
        super(layout);
        this.radius = radius;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Theme.SURFACE);
        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1,
                getHeight() - 1, radius * 2, radius * 2));
        g2.setColor(Theme.BORDER);
        g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1.5f,
                getHeight() - 1.5f, radius * 2, radius * 2));
        g2.dispose();
    }
}
