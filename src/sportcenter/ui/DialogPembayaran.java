package sportcenter.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.time.LocalDate;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTextArea;

import sportcenter.model.Fasilitas;
import sportcenter.model.Pembayaran;
import sportcenter.model.Pemesanan;
import sportcenter.service.SlotTidakTersediaException;
import sportcenter.service.SportCenterService;
import sportcenter.util.Format;
import sportcenter.util.ProsesPembayaran;

/** Dialog pembayaran; proses dijalankan di thread terpisah. */
public class DialogPembayaran extends JDialog {

    private final SportCenterService service = SportCenterService.getInstance();
    private final Fasilitas fasilitas;
    private final LocalDate tanggal;
    private final int jamMulai;
    private final int durasi;
    private final Pembayaran pembayaran;
    private final int total;
    private final JProgressBar progres = new JProgressBar(0, 100);
    private final JLabel status = Ui.label("Siap membayar", Theme.font(Font.PLAIN, 11),
            Theme.MUTED);
    private final Tombol tombolBayar = Tombol.emas("BAYAR SEKARANG");
    private final Tombol tombolBatal = new Tombol("Batal", Theme.BG, Theme.MUTED);
    private ProsesPembayaran proses;
    private Pemesanan pemesanan;

    public DialogPembayaran(Window owner, Fasilitas fasilitas, LocalDate tanggal,
                            int jamMulai, int durasi, Pembayaran pembayaran) {
        super(owner, "Pembayaran", ModalityType.APPLICATION_MODAL);
        this.fasilitas = fasilitas;
        this.tanggal = tanggal;
        this.jamMulai = jamMulai;
        this.durasi = durasi;
        this.pembayaran = pembayaran;
        this.total = pembayaran.hitungTotal(fasilitas.hitungBiaya(durasi));

        setSize(570, 460);
        setResizable(false);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.SURFACE);

        add(buatIsi(), BorderLayout.CENTER);
        add(buatTombol(), BorderLayout.SOUTH);

        tombolBayar.addActionListener(e -> mulaiBayar());
        tombolBatal.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(tombolBayar);
    }

    public Pemesanan getPemesanan() {
        return pemesanan;
    }

    private JPanel buatIsi() {
        JPanel isi = new JPanel();
        isi.setBackground(Theme.SURFACE);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.setBorder(BorderFactory.createEmptyBorder(18, 22, 10, 22));

        JLabel judul = Ui.label("KONFIRMASI PEMBAYARAN", Theme.font(Font.BOLD, 18), Theme.INK);
        JPanel barisJudul = Ui.transparan();
        barisJudul.setLayout(new BorderLayout());
        barisJudul.add(judul, BorderLayout.WEST);
        barisJudul.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        isi.add(barisJudul);
        isi.add(Box.createVerticalStrut(10));

        JPanel ringkasan = new JPanel(new BorderLayout(10, 4));
        ringkasan.setBackground(Theme.BG);
        ringkasan.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        ringkasan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 86));
        JLabel nama = Ui.label(fasilitas.getNama(), Theme.font(Font.BOLD, 14), Theme.INK);
        JLabel waktu = Ui.kecil(Format.tanggalPanjang(tanggal) + "  •  "
                + Format.jam(jamMulai) + "–" + Format.jam(jamMulai + durasi)
                + "  •  " + durasi + " jam");
        ringkasan.add(nama, BorderLayout.NORTH);
        ringkasan.add(waktu, BorderLayout.CENTER);
        JLabel totalLabel = Ui.label(Format.rupiah(total), Theme.font(Font.BOLD, 17), Theme.BLUE);
        ringkasan.add(totalLabel, BorderLayout.EAST);
        isi.add(ringkasan);
        isi.add(Box.createVerticalStrut(12));

        JPanel metode = Ui.transparan();
        metode.setLayout(new BoxLayout(metode, BoxLayout.Y_AXIS));
        JPanel barisMetode = Ui.transparan();
        barisMetode.setLayout(new BorderLayout());
        barisMetode.add(Ui.label(pembayaran.getNama(),
                Theme.font(Font.BOLD, 13), Theme.INK), BorderLayout.WEST);
        barisMetode.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        metode.add(barisMetode);
        if (!"QRIS".equals(pembayaran.getKode())) {
            metode.add(Ui.label("Tujuan: " + pembayaran.getTujuan(),
                    Theme.mono(Font.BOLD, 11), Theme.BLUE));
        }
        JTextArea instruksi = new JTextArea(pembayaran.getInstruksi());
        instruksi.setEditable(false);
        instruksi.setFocusable(false);
        instruksi.setLineWrap(true);
        instruksi.setWrapStyleWord(true);
        instruksi.setFont(Theme.font(Font.PLAIN, 11));
        instruksi.setForeground(Theme.MUTED);
        instruksi.setBackground(Theme.SURFACE);
        instruksi.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        instruksi.setRows(4);
        instruksi.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));
        metode.add(instruksi);
        metode.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
        isi.add(metode);
        isi.add(Box.createVerticalStrut(12));

        progres.setStringPainted(true);
        progres.setFont(Theme.font(Font.BOLD, 10));
        progres.setForeground(Theme.BLUE);
        progres.setBackground(Theme.BG);
        progres.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        progres.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        isi.add(progres);
        isi.add(Box.createVerticalStrut(4));
        status.setAlignmentX(LEFT_ALIGNMENT);
        isi.add(status);
        isi.add(Box.createVerticalStrut(6));
        JLabel demo = Ui.label("Mode demo: pembayaran disimulasikan.",
                Theme.font(Font.PLAIN, 9), Theme.AMBER);
        demo.setAlignmentX(LEFT_ALIGNMENT);
        isi.add(demo);
        return isi;
    }

    private JPanel buatTombol() {
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        bawah.setBackground(Theme.BG);
        bawah.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER));
        bawah.add(tombolBatal);
        bawah.add(tombolBayar);
        return bawah;
    }

    private void mulaiBayar() {
        tombolBayar.setEnabled(false);
        tombolBatal.setEnabled(false);
        status.setForeground(Theme.BLUE);
        status.setText("Memproses pembayaran...");
        progres.setValue(0);

        proses = new ProsesPembayaran(new ProsesPembayaran.Pendengar() {
            @Override
            public void kemajuan(int persen, String pesan) {
                progres.setValue(persen);
                status.setText(pesan + "...");
            }

            @Override
            public void selesai() {
                if (!isDisplayable()) {
                    return;
                }
                try {
                    pemesanan = service.pesan(fasilitas, tanggal, jamMulai, durasi,
                            pembayaran);
                    progres.setValue(100);
                    status.setForeground(Theme.GREEN);
                    status.setText("Pembayaran berhasil.");
                    JOptionPane.showMessageDialog(DialogPembayaran.this,
                            "Pembayaran berhasil.\nKode booking: "
                                    + pemesanan.getKode(),
                            "Pembayaran Berhasil",
                            JOptionPane.INFORMATION_MESSAGE);
                    dispose();
                } catch (SlotTidakTersediaException ex) {
                    gagal(ex.getMessage());
                }
            }

            @Override
            public void dibatalkan() {
                gagal("Pembayaran dibatalkan.");
            }
        });
        proses.start();
    }

    private void gagal(String pesan) {
        status.setForeground(Theme.RED);
        status.setText(pesan);
        tombolBayar.setEnabled(true);
        tombolBatal.setEnabled(true);
        JOptionPane.showMessageDialog(this, pesan, "Pembayaran Gagal",
                JOptionPane.ERROR_MESSAGE);
    }
}
