package sportcenter.ui;

import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/** Jendela utama: login lalu masuk ke halaman aplikasi. */
public class AppFrame extends JFrame {

    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private final LoginPanel loginPanel;
    private MainPanel mainPanel;

    public AppFrame() {
        setTitle("UNRAM Sport Center");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 740);
        setMinimumSize(new Dimension(960, 640));
        setLocationRelativeTo(null);
        setIconImage(buatIkon());

        loginPanel = new LoginPanel(this);
        root.add(loginPanel, "login");
        setContentPane(root);
        cards.show(root, "login");
        getRootPane().setDefaultButton(loginPanel.getTombolMasuk());
    }

    public void loginBerhasil() {
        if (mainPanel != null) {
            return;
        }
        mainPanel = new MainPanel(this);
        root.add(mainPanel, "utama");
        root.revalidate();
        root.repaint();
        cards.show(root, "utama");
        getRootPane().setDefaultButton(null);
    }

    public void keluar() {
        int jawab = JOptionPane.showConfirmDialog(this,
                "Keluar dari akun?", "Konfirmasi",
                JOptionPane.YES_NO_OPTION);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }
        if (mainPanel != null) {
            mainPanel.hentikan();
            root.remove(mainPanel);
            mainPanel = null;
        }
        loginPanel.reset();
        cards.show(root, "login");
        getRootPane().setDefaultButton(loginPanel.getTombolMasuk());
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
