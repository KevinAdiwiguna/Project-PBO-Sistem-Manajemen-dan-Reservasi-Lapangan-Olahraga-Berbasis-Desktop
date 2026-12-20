package sportcenter.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

import sportcenter.model.Pemesanan;

/** Kumpulan pembantu kecil untuk menyusun komponen Swing. */
public final class Ui {

    private Ui() {
    }

    public static JLabel label(String teks, Font font, Color warna) {
        JLabel label = new JLabel(teks);
        label.setFont(font);
        label.setForeground(warna);
        label.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        return label;
    }

    public static JLabel judul(String teks, int ukuran) {
        return label(teks, Theme.font(Font.BOLD, ukuran), Theme.INK);
    }

    public static JLabel kecil(String teks) {
        return label(teks, Theme.font(Font.PLAIN, 11), Theme.MUTED);
    }

    public static JLabel mono(String teks, int ukuran) {
        return label(teks, Theme.mono(Font.PLAIN, ukuran), Theme.MUTED);
    }

    public static JPanel transparan() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        return panel;
    }

    public static JPanel putih() {
        JPanel panel = new JPanel();
        panel.setBackground(Theme.SURFACE);
        return panel;
    }

    public static JPanel bg() {
        JPanel panel = new JPanel();
        panel.setBackground(Theme.BG);
        return panel;
    }

    public static JScrollPane gulir(Component isi) {
        JScrollPane scroll = new JScrollPane(isi);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.BG);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        JScrollBar bar = scroll.getVerticalScrollBar();
        bar.setUnitIncrement(18);
        return scroll;
    }

    public static void gayaField(JTextField field) {
        field.setFont(Theme.font(Font.PLAIN, 13));
        field.setForeground(Theme.INK);
        field.setCaretColor(Theme.BLUE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
    }

    public static void gayaCombo(JComboBox<?> combo) {
        combo.setFont(Theme.font(Font.PLAIN, 12));
        combo.setForeground(Theme.INK);
        combo.setBackground(Theme.SURFACE);
        combo.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        combo.setPreferredSize(new Dimension(220, 34));
    }

    public static JLabel badge(String teks, Color latar, Color teksWarna) {
        JLabel label = new JLabel(teks);
        label.setFont(Theme.mono(Font.BOLD, 10));
        label.setForeground(teksWarna);
        label.setBackground(latar);
        label.setOpaque(true);
        label.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        return label;
    }

    public static String rupiah(int nilai) {
        return sportcenter.util.Format.rupiah(nilai);
    }

    /** Ringkasan e-tiket sederhana untuk JOptionPane. */
    public static JPanel detailPemesanan(Pemesanan p) {
        JPanel panel = new JPanel();
        panel.setLayout(new javax.swing.BoxLayout(panel, javax.swing.BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));

        panel.add(label(p.getKode(), Theme.font(Font.BOLD, 17), Theme.BLUE));
        panel.add(javax.swing.Box.createVerticalStrut(6));
        panel.add(label(p.getFasilitas().getNama(), Theme.font(Font.BOLD, 13), Theme.INK));
        panel.add(label(sportcenter.util.Format.tanggalPanjang(p.getTanggal()),
                Theme.font(Font.PLAIN, 12), Theme.MUTED));
        panel.add(label(p.getRentangJam() + "  •  " + p.getDurasi() + " jam",
                Theme.font(Font.PLAIN, 12), Theme.MUTED));
        panel.add(javax.swing.Box.createVerticalStrut(6));
        panel.add(label("Metode: " + p.getPembayaran().getNama(),
                Theme.font(Font.PLAIN, 12), Theme.INK));
        panel.add(label("Total: " + p.getTotalFormat(),
                Theme.font(Font.BOLD, 13), Theme.INK));
        panel.add(label("Status: " + p.getStatus().getLabel(),
                Theme.font(Font.PLAIN, 12), Theme.INK));
        panel.add(javax.swing.Box.createVerticalStrut(8));
        panel.add(label("Pemesan: " + sportcenter.service.SportCenterService
                        .getInstance().getPengguna().getNama(),
                Theme.font(Font.PLAIN, 11), Theme.MUTED));
        panel.add(label("Tunjukkan kode booking ini di loket.",
                Theme.font(Font.PLAIN, 11), Theme.MUTED));
        if (p.getStatus() == sportcenter.model.StatusPemesanan.DIBATALKAN) {
            panel.add(javax.swing.Box.createVerticalStrut(4));
            panel.add(label("PEMESANAN DIBATALKAN",
                    Theme.font(Font.BOLD, 11), Theme.RED));
        }
        return panel;
    }
}
