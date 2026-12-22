package sportcenter.ui;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import javax.swing.JFrame;
import javax.swing.JOptionPane;

/** Jendela utama aplikasi; langsung membuka halaman petugas loket. */
public class AppFrame extends JFrame {

    private final MainPanel mainPanel;

    public AppFrame() {
        setTitle("UNRAM Sport Center");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 740);
        setMinimumSize(new Dimension(960, 640));
        setLocationRelativeTo(null);
        setIconImage(buatIkon());

        mainPanel = new MainPanel(this);
        setContentPane(mainPanel);
    }

    public void keluar() {
        int jawab = JOptionPane.showConfirmDialog(this,
                "Keluar dari aplikasi?", "Konfirmasi",
                JOptionPane.YES_NO_OPTION);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }
        mainPanel.hentikan();
        dispose();
    }

    private BufferedImage buatIkon() {
        BufferedImage gambar = new BufferedImage(48, 48, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = gambar.createGraphics();
        g2.setColor(Theme.GOLD);
        g2.fillRoundRect(0, 0, 48, 48, 12, 12);
        g2.setColor(Theme.NAVY);
        g2.setFont(Theme.font(java.awt.Font.BOLD, 24));
        g2.drawString("S", 16, 34);
        g2.dispose();
        return gambar;
    }
}
