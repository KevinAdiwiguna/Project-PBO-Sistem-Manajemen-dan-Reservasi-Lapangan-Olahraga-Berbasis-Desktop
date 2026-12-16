package sportcenter.ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JButton;

/** Tombol sederhana dengan warna datar dan efek hover. */
public class Tombol extends JButton {

    private final Color latar;
    private final Color warnaTeks;
    private boolean hover;

    public Tombol(String teks, Color latar, Color warnaTeks) {
        super(teks);
        this.latar = latar;
        this.warnaTeks = warnaTeks;
        setFont(Theme.font(java.awt.Font.BOLD, 12));
        setForeground(warnaTeks);
        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setFocusable(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(9, 15, 9, 15));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                repaint();
            }
        });
    }

    public static Tombol utama(String teks) {
        return new Tombol(teks, Theme.BLUE, Color.WHITE);
    }

    public static Tombol emas(String teks) {
        return new Tombol(teks, Theme.GOLD, Theme.INK);
    }

    public static Tombol putih(String teks) {
        return new Tombol(teks, Color.WHITE, Theme.INK);
    }

    public static Tombol bahaya(String teks) {
        return new Tombol(teks, Theme.RED_SOFT, Theme.RED);
    }

    public static Tombol gelap(String teks) {
        return new Tombol(teks, Theme.NAVY, Color.WHITE);
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        int lebar = fm.stringWidth(getText()) + 30;
        int tinggi = Math.max(36, fm.getHeight() + 18);
        return new Dimension(lebar, tinggi);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
        Color isi = hover ? latar.darker() : latar;
        if (!isEnabled()) {
            isi = new Color(0xE2E6ED);
        }
        g2.setColor(isi);
        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));

        g2.setFont(getFont());
        g2.setColor(isEnabled() ? warnaTeks : Theme.MUTED_SOFT);
        FontMetrics fm = g2.getFontMetrics();
        String teks = getText();
        g2.drawString(teks, (getWidth() - fm.stringWidth(teks)) / 2,
                (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
