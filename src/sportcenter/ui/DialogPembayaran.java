package sportcenter.ui;

import java.awt.BorderLayout;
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
    private final String namaPelanggan;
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

    public DialogPembayaran(Window owner, Fasilitas fasilitas, String namaPelanggan,
                            LocalDate tanggal, int jamMulai, int durasi,
                            Pembayaran pembayaran) {
        super(owner, "Pembayaran", ModalityType.APPLICATION_MODAL);
        this.fasilitas = fasilitas;
        this.namaPelanggan = namaPelanggan;
        this.tanggal = tanggal;
        this.jamMulai = jamMulai;
        this.durasi = durasi;
        this.pembayaran = pembayaran;
        this.total = pembayaran.hitungTotal(fasilitas.hitungBiaya(durasi));

        setSize(570, 480);
        setResizable(false);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.SURFACE);

        add(buatIsi(), BorderLayout.CENTER);
        add(buatTombol(), BorderLayout.SOUTH);

        tombolBayar.addActionListener(e -> mulaiBayar());
        tombolBatal.addActionListener(e -> {
            if (proses != null && proses.isAlive()) {
                proses.batalkan();
            } else {
                dispose();
            }
        });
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
        barisJudul.setAlignmentX(LEFT_ALIGNMENT);
        barisJudul.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        isi.add(barisJudul);
        isi.add(Box.createVerticalStrut(10));

        JPanel ringkasan = new JPanel(new BorderLayout(10, 4));
        ringkasan.setBackground(Theme.BG);
        ringkasan.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        ringkasan.setAlignmentX(LEFT_ALIGNMENT);
        ringkasan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 104));
        JLabel nama = Ui.label(fasilitas.getNama(), Theme.font(Font.BOLD, 14), Theme.INK);
        JPanel tengah = Ui.transparan();
        tengah.setLayout(new BoxLayout(tengah, BoxLayout.Y_AXIS));
        tengah.add(Ui.label("Pelanggan: " + namaPelanggan,
                Theme.font(Font.BOLD, 11), Theme.INK));
        tengah.add(Ui.kecil(Format.tanggalPanjang(tanggal) + "  •  "
                + Format.jam(jamMulai) + "–" + Format.jam(jamMulai + durasi)
                + "  •  " + durasi + " jam"));
        ringkasan.add(nama, BorderLayout.NORTH);
        ringkasan.add(tengah, BorderLayout.CENTER);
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
        metode.setAlignmentX(LEFT_ALIGNMENT);
        metode.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
        isi.add(metode);
        isi.add(Box.createVerticalStrut(12));

        progres.setStringPainted(true);
        progres.setFont(Theme.font(Font.BOLD, 10));
        progres.setForeground(Theme.BLUE);
        progres.setBackground(Theme.BG);
        progres.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        progres.setAlignmentX(LEFT_ALIGNMENT);
        progres.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        isi.add(progres);
        isi.add(Box.createVerticalStrut(4));
        JPanel barisStatus = Ui.transparan();
        barisStatus.setLayout(new BorderLayout());
        barisStatus.setAlignmentX(LEFT_ALIGNMENT);
        barisStatus.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));
        barisStatus.add(status, BorderLayout.WEST);
        isi.add(barisStatus);
        isi.add(Box.createVerticalStrut(4));
        JLabel demo = Ui.label("Mode demo: pembayaran disimulasikan.",
                Theme.font(Font.PLAIN, 9), Theme.AMBER);
        JPanel barisDemo = Ui.transparan();
        barisDemo.setLayout(new BorderLayout());
        barisDemo.setAlignmentX(LEFT_ALIGNMENT);
        barisDemo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 14));
        barisDemo.add(demo, BorderLayout.WEST);
        isi.add(barisDemo);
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
        status.setForeground(Theme.BLUE);
        status.setText("Memproses pembayaran...");
        progres.setValue(0);

        proses = new ProsesPembayaran(new ProsesPembayaran.PemantauPembayaran() {
            @Override
            public void kemajuan(int persen, String pesan) {
                progres.setValue(persen);
                status.setText(pesan + "...");
            }

            @Override
            public void selesai() {
                proses = null;
                if (!isDisplayable()) {
                    return;
                }
                try {
                    pemesanan = service.pesan(fasilitas, namaPelanggan, tanggal,
                            jamMulai, durasi, pembayaran);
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
                proses = null;
                status.setForeground(Theme.MUTED);
                status.setText("Pembayaran dibatalkan.");
                tombolBayar.setEnabled(true);
            }
        });
        proses.start();
    }

    private void gagal(String pesan) {
        proses = null;
        status.setForeground(Theme.RED);
        status.setText(pesan);
        tombolBayar.setEnabled(true);
        JOptionPane.showMessageDialog(this, pesan, "Pembayaran Gagal",
                JOptionPane.ERROR_MESSAGE);
    }
}
