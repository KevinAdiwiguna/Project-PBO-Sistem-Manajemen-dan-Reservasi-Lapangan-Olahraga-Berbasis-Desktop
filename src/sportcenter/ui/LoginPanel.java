package sportcenter.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import sportcenter.service.SportCenterService;

/** Halaman login dengan satu akun demo. */
public class LoginPanel extends JPanel {

    private final AppFrame app;
    private final JTextField kolomNim = new JTextField();
    private final JPasswordField kolomSandi = new JPasswordField();
    private final JLabel labelError = new JLabel(" ");
    private final Tombol tombolMasuk = Tombol.emas("MASUK");

    public LoginPanel(AppFrame app) {
        this.app = app;
        setLayout(new BorderLayout());
        setBackground(Theme.BG);
        add(buatPanelKiri(), BorderLayout.WEST);
        add(buatPanelKanan(), BorderLayout.CENTER);
    }

    public Tombol getTombolMasuk() {
        return tombolMasuk;
    }

    public void reset() {
        kolomNim.setText("");
        kolomSandi.setText("");
        labelError.setText(" ");
        tombolMasuk.setEnabled(true);
        kolomNim.requestFocusInWindow();
    }

    private JPanel buatPanelKiri() {
        JPanel kiri = new JPanel();
        kiri.setBackground(Theme.NAVY);
        kiri.setPreferredSize(new Dimension(430, 0));
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));
        kiri.setBorder(BorderFactory.createEmptyBorder(44, 40, 34, 36));

        JLabel kecil = Ui.mono("// UNRAM SPORT CENTER", 10);
        kecil.setForeground(Theme.GOLD);
        kecil.setAlignmentX(LEFT_ALIGNMENT);

        JLabel sport = Ui.label("SPORT", Theme.font(Font.BOLD, 52), Color.WHITE);
        sport.setAlignmentX(LEFT_ALIGNMENT);
        JLabel center = Ui.label("CENTER", Theme.font(Font.BOLD, 52), Theme.GOLD);
        center.setAlignmentX(LEFT_ALIGNMENT);

        JPanel garis = new JPanel();
        garis.setBackground(Theme.GOLD);
        garis.setMaximumSize(new Dimension(54, 3));
        garis.setPreferredSize(new Dimension(54, 3));
        garis.setAlignmentX(LEFT_ALIGNMENT);

        JLabel penjelasan = new JLabel("<html><div style='width:310px'>"
                + "Gelanggang mahasiswa dan umum Universitas Mataram. "
                + "Satu akun untuk memesan seluruh arena."
                + "</div></html>");
        penjelasan.setFont(Theme.font(Font.PLAIN, 12));
        penjelasan.setForeground(new Color(220, 230, 244));
        penjelasan.setAlignmentX(LEFT_ALIGNMENT);

        kiri.add(kecil);
        kiri.add(Box.createVerticalStrut(18));
        kiri.add(sport);
        kiri.add(center);
        kiri.add(Box.createVerticalStrut(14));
        kiri.add(garis);
        kiri.add(Box.createVerticalStrut(18));
        kiri.add(penjelasan);
        kiri.add(Box.createVerticalGlue());

        JLabel info = Ui.mono("9 ARENA  •  RP 10.000/JAM  •  07.00–22.00 WITA", 9);
        info.setForeground(new Color(200, 212, 230));
        info.setAlignmentX(LEFT_ALIGNMENT);
        kiri.add(info);
        JLabel copyright = Ui.mono("UNRAM SPORT CENTER © 2026  •  MATARAM", 8);
        copyright.setForeground(new Color(150, 166, 190));
        copyright.setAlignmentX(LEFT_ALIGNMENT);
        copyright.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        kiri.add(copyright);
        return kiri;
    }

    private JPanel buatPanelKanan() {
        JPanel kanan = Ui.putih();
        kanan.setLayout(new GridBagLayout());
        kanan.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JPanel form = Ui.transparan();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setPreferredSize(new Dimension(360, 430));
        form.setMaximumSize(new Dimension(390, 520));

        JLabel kecil = Ui.mono("// MASUK AKUN  •  01", 10);
        kecil.setForeground(Theme.BLUE);
        kecil.setAlignmentX(LEFT_ALIGNMENT);
        JLabel judul = Ui.label("MASUK", Theme.font(Font.BOLD, 34), Theme.INK);
        judul.setAlignmentX(LEFT_ALIGNMENT);
        JLabel sub = new JLabel("<html><div style='width:340px'>"
                + "Masuk untuk melihat jadwal dan memesan lapangan."
                + "</div></html>");
        sub.setFont(Theme.font(Font.PLAIN, 12));
        sub.setForeground(Theme.MUTED);
        sub.setAlignmentX(LEFT_ALIGNMENT);
        sub.setBorder(BorderFactory.createEmptyBorder(2, 0, 20, 0));

        JLabel labelNim = Ui.mono("USERNAME", 9);
        labelNim.setAlignmentX(LEFT_ALIGNMENT);
        kolomNim.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        kolomNim.setAlignmentX(LEFT_ALIGNMENT);
        Ui.gayaField(kolomNim);
        kolomNim.addActionListener(e -> masuk());

        JLabel labelSandi = Ui.mono("KATA SANDI", 9);
        labelSandi.setAlignmentX(LEFT_ALIGNMENT);
        labelSandi.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        kolomSandi.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        kolomSandi.setAlignmentX(LEFT_ALIGNMENT);
        Ui.gayaField(kolomSandi);
        kolomSandi.addActionListener(e -> masuk());

        labelError.setFont(Theme.font(Font.PLAIN, 11));
        labelError.setForeground(Theme.RED);
        labelError.setAlignmentX(LEFT_ALIGNMENT);
        labelError.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));

        tombolMasuk.setAlignmentX(LEFT_ALIGNMENT);
        tombolMasuk.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        tombolMasuk.addActionListener(e -> masuk());

        JPanel demo = new JPanel(new BorderLayout(0, 3));
        demo.setBackground(Theme.BLUE_SOFT);
        demo.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        demo.setAlignmentX(LEFT_ALIGNMENT);
        demo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
        demo.add(Ui.label("AKUN DEMO", Theme.mono(Font.BOLD, 9), Theme.BLUE), BorderLayout.NORTH);
        demo.add(Ui.label("USERNAME " + SportCenterService.NIM_DEMO
                        + "  •  SANDI " + SportCenterService.SANDI_DEMO,
                Theme.mono(Font.PLAIN, 10), Theme.INK), BorderLayout.CENTER);

        JLabel catatan = Ui.label("Project PBO • satu akun • tarif seragam",
                Theme.font(Font.PLAIN, 10), Theme.MUTED_SOFT);
        catatan.setAlignmentX(LEFT_ALIGNMENT);
        catatan.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        form.add(kecil);
        form.add(Box.createVerticalStrut(4));
        form.add(judul);
        form.add(sub);
        form.add(labelNim);
        form.add(Box.createVerticalStrut(5));
        form.add(kolomNim);
        form.add(labelSandi);
        form.add(Box.createVerticalStrut(5));
        form.add(kolomSandi);
        form.add(labelError);
        form.add(tombolMasuk);
        form.add(Box.createVerticalStrut(16));
        form.add(demo);
        form.add(catatan);
        form.add(Box.createVerticalGlue());
        JLabel footer = Ui.mono("UNRAM SPORT CENTER  •  JL. MAJAPAHIT NO. 62 MATARAM", 8);
        footer.setForeground(Theme.MUTED_SOFT);
        footer.setAlignmentX(LEFT_ALIGNMENT);
        footer.setHorizontalAlignment(SwingConstants.LEFT);
        form.add(footer);
        kanan.add(form);
        return kanan;
    }

    private void masuk() {
        SportCenterService layanan = SportCenterService.getInstance();
        String nim = kolomNim.getText().trim();
        String sandi = new String(kolomSandi.getPassword());

        if (nim.isEmpty() || sandi.isEmpty()) {
            labelError.setText("Username dan kata sandi belum diisi.");
            return;
        }
        if (!layanan.autentikasi(nim, sandi)) {
            labelError.setText("Username atau kata sandi salah.");
            return;
        }
        labelError.setText(" ");
        app.loginBerhasil();
    }
}
