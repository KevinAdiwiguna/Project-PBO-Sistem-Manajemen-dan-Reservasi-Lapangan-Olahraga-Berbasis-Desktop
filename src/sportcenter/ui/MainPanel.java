package sportcenter.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.MatteBorder;

import sportcenter.model.Fasilitas;
import sportcenter.model.Pemesanan;
import sportcenter.service.SportCenterService;
import sportcenter.util.Format;
import sportcenter.util.JamDigital;

/** Kerangka aplikasi: header, navigasi, isi halaman, dan footer. */
public class MainPanel extends JPanel {

    private final AppFrame app;
    private final SportCenterService service = SportCenterService.getInstance();
    private final CardLayout cards = new CardLayout();
    private final JPanel isi = new JPanel(cards);
    private final JLabel jam = Ui.label("", Theme.font(Font.BOLD, 12), Theme.INK);
    private final JLabel tanggal = Ui.label("", Theme.mono(Font.PLAIN, 9), Theme.MUTED);
    private final JButton navBeranda = navButton("Beranda");
    private final JButton navFasilitas = navButton("Arena");
    private final JButton navRiwayat = navButton("Riwayat");

    private final BerandaPanel beranda;
    private final FasilitasPanel fasilitas;
    private final RiwayatPanel riwayat;
    private JamDigital jamDigital;

    public MainPanel(AppFrame app) {
        this.app = app;
        setLayout(new BorderLayout());
        setBackground(Theme.BG);

        beranda = new BerandaPanel(this);
        fasilitas = new FasilitasPanel(this);
        riwayat = new RiwayatPanel(this);
        isi.setBackground(Theme.BG);
        isi.add(beranda, "beranda");
        isi.add(fasilitas, "fasilitas");
        isi.add(riwayat, "riwayat");

        add(buatHeader(), BorderLayout.NORTH);
        add(isi, BorderLayout.CENTER);
        add(buatFooter(), BorderLayout.SOUTH);

        navBeranda.addActionListener(e -> tampil("beranda"));
        navFasilitas.addActionListener(e -> tampil("fasilitas"));
        navRiwayat.addActionListener(e -> tampil("riwayat"));

        tampil("beranda");
        jamDigital = new JamDigital(waktu -> {
            jam.setText(Format.waktu(waktu.toLocalTime()) + " WITA");
            tanggal.setText(Format.tanggalRingkas(waktu.toLocalDate()));
        });
        jamDigital.start();
    }

    public void tampil(String kunci) {
        cards.show(isi, kunci);
        navBeranda.setForeground(kunci.equals("beranda") ? Theme.BLUE : Theme.MUTED);
        navFasilitas.setForeground(kunci.equals("fasilitas") ? Theme.BLUE : Theme.MUTED);
        navRiwayat.setForeground(kunci.equals("riwayat") ? Theme.BLUE : Theme.MUTED);
        if (kunci.equals("beranda")) {
            beranda.muatUlang();
        } else if (kunci.equals("riwayat")) {
            riwayat.muatUlang();
        }
    }

    public void bukaPemesanan(Fasilitas fasilitasDipilih) {
        DialogPemesanan dialog = new DialogPemesanan(
                SwingUtilities.getWindowAncestor(this), fasilitasDipilih);
        dialog.setVisible(true);
        Pemesanan pesanan = dialog.getPemesanan();
        if (pesanan != null) {
            beranda.muatUlang();
            riwayat.muatUlang();
            tampilkanDetail(pesanan);
        }
    }

    public void tampilkanDetail(Pemesanan pesanan) {
        JOptionPane.showMessageDialog(this, Ui.detailPemesanan(pesanan),
                "Detail Pemesanan " + pesanan.getKode(),
                JOptionPane.INFORMATION_MESSAGE);
    }

    public void hentikan() {
        if (jamDigital != null) {
            jamDigital.hentikan();
        }
    }

    private JPanel buatHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.SURFACE);
        header.setBorder(new MatteBorder(0, 0, 1, 0, Theme.BORDER));
        JPanel dalam = new JPanel(new BorderLayout(16, 0));
        dalam.setOpaque(false);
        dalam.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JPanel merek = Ui.transparan();
        merek.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));
        JLabel logo = Ui.label("S", Theme.font(Font.BOLD, 20), Theme.NAVY);
        logo.setOpaque(true);
        logo.setBackground(Theme.GOLD);
        logo.setPreferredSize(new Dimension(36, 36));
        logo.setHorizontalAlignment(JLabel.CENTER);
        merek.add(logo);
        JPanel nama = Ui.transparan();
        nama.setLayout(new BoxLayout(nama, BoxLayout.Y_AXIS));
        nama.add(Ui.label("UNRAM SPORT CENTER", Theme.font(Font.BOLD, 14), Theme.INK));
        nama.add(Ui.mono("LOKET PEMESANAN ARENA", 8));
        merek.add(nama);
        dalam.add(merek, BorderLayout.WEST);

        JPanel navigasi = Ui.transparan();
        navigasi.setLayout(new FlowLayout(FlowLayout.LEFT, 18, 8));
        navigasi.add(navBeranda);
        navigasi.add(navFasilitas);
        navigasi.add(navRiwayat);
        dalam.add(navigasi, BorderLayout.CENTER);

        JPanel kanan = Ui.transparan();
        kanan.setLayout(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        JPanel waktu = Ui.transparan();
        waktu.setLayout(new BoxLayout(waktu, BoxLayout.Y_AXIS));
        waktu.add(tanggal);
        waktu.add(jam);
        kanan.add(waktu);
        JPanel petugas = Ui.transparan();
        petugas.setLayout(new BoxLayout(petugas, BoxLayout.Y_AXIS));
        petugas.add(Ui.label("PETUGAS LOKET", Theme.font(Font.BOLD, 11), Theme.INK));
        petugas.add(Ui.mono("KASIR / ADMIN", 8));
        kanan.add(petugas);
        Tombol keluar = new Tombol("Keluar", Theme.BG, Theme.MUTED);
        keluar.addActionListener(e -> app.keluar());
        kanan.add(keluar);
        dalam.add(kanan, BorderLayout.EAST);

        header.add(dalam, BorderLayout.CENTER);
        return header;
    }

    private JPanel buatFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Theme.SURFACE);
        footer.setBorder(new MatteBorder(1, 0, 0, 0, Theme.BORDER));
        footer.setPreferredSize(new Dimension(0, 28));
        JPanel dalam = Ui.transparan();
        dalam.setLayout(new BorderLayout());
        dalam.setBorder(BorderFactory.createEmptyBorder(6, 20, 6, 20));
        dalam.add(Ui.mono("SISTEM PEMESANAN ARENA", 8), BorderLayout.WEST);
        JLabel tengah = Ui.mono("TARIF SERAGAM RP 10.000/JAM  •  "
                + service.getDaftarFasilitas().size() + " ARENA", 8);
        tengah.setHorizontalAlignment(JLabel.CENTER);
        dalam.add(tengah, BorderLayout.CENTER);
        JLabel kanan = Ui.mono("UNRAM SPORT CENTER © 2026", 8);
        kanan.setHorizontalAlignment(JLabel.RIGHT);
        dalam.add(kanan, BorderLayout.EAST);
        footer.add(dalam, BorderLayout.CENTER);
        return footer;
    }

    private JButton navButton(String teks) {
        JButton tombol = new JButton(teks);
        tombol.setFont(Theme.font(Font.BOLD, 12));
        tombol.setForeground(Theme.MUTED);
        tombol.setContentAreaFilled(false);
        tombol.setBorderPainted(false);
        tombol.setFocusPainted(false);
        tombol.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        return tombol;
    }
}
