package sportcenter.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

import sportcenter.model.Fasilitas;
import sportcenter.model.Pemesanan;
import sportcenter.service.SportCenterService;
import sportcenter.util.Format;

/** Halaman beranda: salam, ringkasan, dan arena unggulan. */
public class BerandaPanel extends JPanel {

    private final MainPanel main;
    private final SportCenterService service = SportCenterService.getInstance();
    private final JLabel nextNama = Ui.label("", Theme.font(Font.BOLD, 14), Theme.INK);
    private final JLabel nextWaktu = Ui.kecil("");
    private final JLabel nextKode = Ui.mono("", 9);

    public BerandaPanel(MainPanel main) {
        this.main = main;
        setLayout(new BorderLayout());
        setBackground(Theme.BG);

        JPanel konten = new JPanel();
        konten.setLayout(new BoxLayout(konten, BoxLayout.Y_AXIS));
        konten.setBackground(Theme.BG);
        konten.setBorder(BorderFactory.createEmptyBorder(24, 28, 26, 28));

        JPanel judul = Ui.transparan();
        judul.setLayout(new BorderLayout());
        JPanel kiri = Ui.transparan();
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));
        JLabel kecil = Ui.mono("UNIVERSITAS MATARAM  •  SPORT CENTER", 9);
        kecil.setForeground(Theme.BLUE);
        JLabel title = Ui.label("Booking lapangan tanpa antre.",
                Theme.font(Font.BOLD, 25), Theme.INK);
        JLabel sub = Ui.kecil("Pilih arena, tentukan jadwal, lalu bayar dari aplikasi.");
        sub.setBorder(BorderFactory.createEmptyBorder(2, 0, 0, 0));
        kiri.add(kecil);
        kiri.add(title);
        kiri.add(sub);
        judul.add(kiri, BorderLayout.WEST);
        JLabel tarif = Ui.label("Rp 10.000 / jam", Theme.font(Font.BOLD, 14), Theme.BLUE);
        judul.add(tarif, BorderLayout.EAST);
        judul.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        konten.add(judul);
        konten.add(Box.createVerticalStrut(18));

        JPanel info = Ui.transparan();
        info.setLayout(new GridLayout(1, 3, 12, 0));
        info.add(infoCard("ARENA", "9", "Siap dipesan setiap hari"));
        info.add(infoCard("TARIF", "Rp 10.000", "Sama untuk semua arena"));
        info.add(infoCard("OPERASIONAL", "07.00–22.00", "Waktu Indonesia Tengah"));
        info.setMaximumSize(new Dimension(Integer.MAX_VALUE, 86));
        konten.add(info);
        konten.add(Box.createVerticalStrut(18));

        konten.add(kartuJadwal());
        konten.add(Box.createVerticalStrut(24));

        JPanel bagian = Ui.transparan();
        bagian.setLayout(new BorderLayout());
        bagian.add(Ui.label("FASILITAS", Theme.font(Font.BOLD, 18), Theme.INK),
                BorderLayout.WEST);
        Tombol semua = new Tombol("Lihat semua", Theme.BG, Theme.BLUE);
        semua.addActionListener(e -> main.tampil("fasilitas"));
        bagian.add(semua, BorderLayout.EAST);
        bagian.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        konten.add(bagian);
        konten.add(Box.createVerticalStrut(10));

        JPanel grid = Ui.transparan();
        grid.setLayout(new GridLayout(1, 3, 12, 0));
        int nomor = 0;
        for (Fasilitas fasilitas : service.getDaftarFasilitas()) {
            if (nomor >= 3) {
                break;
            }
            grid.add(new KartuFasilitas(fasilitas, main));
            nomor++;
        }
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 218));
        konten.add(grid);
        konten.add(Box.createVerticalStrut(18));
        JLabel footer = Ui.mono("TARIF SERAGAM  •  SATU AKUN  •  PEMBAYARAN SIMULASI", 9);
        konten.add(footer);
        konten.add(Box.createVerticalGlue());

        add(Ui.gulir(konten), BorderLayout.CENTER);
        muatUlang();
    }

    private JPanel infoCard(String label, String nilai, String ket) {
        KartuPanel kartu = new KartuPanel(new BorderLayout(0, 2));
        kartu.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        kartu.add(Ui.mono(label, 9), BorderLayout.NORTH);
        kartu.add(Ui.label(nilai, Theme.font(Font.BOLD, 18), Theme.INK),
                BorderLayout.CENTER);
        kartu.add(Ui.label(ket, Theme.font(Font.PLAIN, 10), Theme.MUTED),
                BorderLayout.SOUTH);
        return kartu;
    }

    private JPanel kartuJadwal() {
        KartuPanel kartu = new KartuPanel(new BorderLayout(12, 0));
        kartu.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        JPanel kiri = Ui.transparan();
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));
        kiri.add(Ui.mono("JADWAL BERIKUTNYA", 9));
        kiri.add(Box.createVerticalStrut(3));
        kiri.add(nextNama);
        kiri.add(nextWaktu);
        kiri.add(nextKode);
        kartu.add(kiri, BorderLayout.CENTER);

        Tombol detail = Tombol.utama("Lihat e-tiket");
        detail.addActionListener(e -> {
            Pemesanan pesanan = service.getJadwalBerikutnya();
            if (pesanan != null) {
                main.tampilkanDetail(pesanan);
            } else {
                main.tampil("fasilitas");
            }
        });
        JPanel kanan = Ui.transparan();
        kanan.setLayout(new FlowLayout(FlowLayout.RIGHT, 0, 8));
        kanan.add(detail);
        kartu.add(kanan, BorderLayout.EAST);
        kartu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));
        return kartu;
    }

    public void muatUlang() {
        Pemesanan pesanan = service.getJadwalBerikutnya();
        if (pesanan == null) {
            nextNama.setText("Belum ada jadwal");
            nextWaktu.setText("Pilih arena untuk mulai memesan.");
            nextKode.setText("SEMUA SLOT TERBUKA");
        } else {
            nextNama.setText(pesanan.getFasilitas().getNama());
            nextWaktu.setText(Format.tanggalPanjang(pesanan.getTanggal())
                    + "  •  " + pesanan.getRentangJam());
            nextKode.setText("KODE " + pesanan.getKode() + "  •  "
                    + pesanan.getPembayaran().getNama());
        }
    }
}
