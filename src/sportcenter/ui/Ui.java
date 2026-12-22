package sportcenter.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

import sportcenter.model.Pemesanan;
import sportcenter.model.StatusPemesanan;
import sportcenter.util.Format;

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

    /** Ringkasan pemesanan sederhana untuk JOptionPane. */
    public static JPanel detailPemesanan(Pemesanan p) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));

        panel.add(label(p.getKode(), Theme.font(Font.BOLD, 17), Theme.BLUE));
        panel.add(Box.createVerticalStrut(6));
        panel.add(label("Pelanggan: " + p.getNamaPelanggan(),
                Theme.font(Font.BOLD, 13), Theme.INK));
        panel.add(label(p.getFasilitas().getNama(),
                Theme.font(Font.BOLD, 13), Theme.INK));
        panel.add(label(Format.tanggalPanjang(p.getTanggal()),
                Theme.font(Font.PLAIN, 12), Theme.MUTED));
        panel.add(label(p.getRentangJam() + "  •  " + p.getDurasi() + " jam",
                Theme.font(Font.PLAIN, 12), Theme.MUTED));
        panel.add(Box.createVerticalStrut(6));
        panel.add(label("Metode: " + p.getPembayaran().getNama(),
                Theme.font(Font.PLAIN, 12), Theme.INK));
        panel.add(label("Total: " + p.getTotalFormat(),
                Theme.font(Font.BOLD, 13), Theme.INK));
        panel.add(label("Status: " + p.getStatus().getLabel(),
                Theme.font(Font.PLAIN, 12), Theme.INK));
        panel.add(Box.createVerticalStrut(8));
        panel.add(label("Tunjukkan kode booking ini kepada petugas loket.",
                Theme.font(Font.PLAIN, 11), Theme.MUTED));
        if (p.getStatus() == StatusPemesanan.DIBATALKAN) {
            panel.add(Box.createVerticalStrut(4));
            panel.add(label("PEMESANAN DIBATALKAN",
                    Theme.font(Font.BOLD, 11), Theme.RED));
        }
        return panel;
    }
}
