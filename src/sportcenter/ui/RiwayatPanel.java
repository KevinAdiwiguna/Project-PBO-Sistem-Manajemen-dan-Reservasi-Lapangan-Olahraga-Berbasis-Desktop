package sportcenter.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import sportcenter.model.Pemesanan;
import sportcenter.model.StatusPemesanan;
import sportcenter.service.SportCenterService;
import sportcenter.util.Format;

/** Riwayat pemesanan dalam bentuk tabel. */
public class RiwayatPanel extends JPanel {

    private final MainPanel main;
    private final SportCenterService service = SportCenterService.getInstance();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Kode", "Pelanggan", "Arena", "Tanggal", "Jam", "Total", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    private final List<Pemesanan> data = new ArrayList<>();
    private final Tombol tombolDetail = Tombol.utama("Lihat detail");
    private final Tombol tombolBatal = Tombol.bahaya("Batalkan");
    private final JLabel nilaiJumlah = Ui.label("0", Theme.font(Font.BOLD, 18), Theme.INK);
    private final JLabel nilaiJam = Ui.label("0", Theme.font(Font.BOLD, 18), Theme.INK);
    private final JLabel nilaiBiaya = Ui.label("Rp 0", Theme.font(Font.BOLD, 18), Theme.INK);

    public RiwayatPanel(MainPanel main) {
        this.main = main;
        setLayout(new BorderLayout());
        setBackground(Theme.BG);

        JPanel konten = new JPanel(new BorderLayout(0, 14));
        konten.setBackground(Theme.BG);
        konten.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JPanel atas = new JPanel();
        atas.setLayout(new BoxLayout(atas, BoxLayout.Y_AXIS));
        atas.setOpaque(false);
        JLabel kecil = Ui.mono("RIWAYAT  •  SEMUA PELANGGAN", 9);
        kecil.setForeground(Theme.BLUE);
        kecil.setAlignmentX(LEFT_ALIGNMENT);
        JLabel judul = Ui.label("RIWAYAT PEMESANAN", Theme.font(Font.BOLD, 26), Theme.INK);
        judul.setAlignmentX(LEFT_ALIGNMENT);
        atas.add(kecil);
        atas.add(judul);
        atas.add(Box.createVerticalStrut(12));

        JPanel statistik = Ui.transparan();
        statistik.setLayout(new GridLayout(1, 3, 12, 0));
        statistik.add(statCard("JUMLAH PESANAN", nilaiJumlah));
        statistik.add(statCard("TOTAL JAM", nilaiJam));
        statistik.add(statCard("TOTAL BIAYA", nilaiBiaya));
        statistik.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
        atas.add(statistik);
        konten.add(atas, BorderLayout.NORTH);

        konten.add(kartuTabel(), BorderLayout.CENTER);
        add(konten, BorderLayout.CENTER);

        siapkanTabel();
        muatUlang();
    }

    private JPanel statCard(String label, JLabel nilai) {
        KartuPanel kartu = new KartuPanel(new BorderLayout(0, 2));
        kartu.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        kartu.add(Ui.mono(label, 9), BorderLayout.NORTH);
        kartu.add(nilai, BorderLayout.CENTER);
        return kartu;
    }

    private JPanel kartuTabel() {
        KartuPanel kartu = new KartuPanel(new BorderLayout(0, 10));
        kartu.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel atas = Ui.transparan();
        atas.setLayout(new BorderLayout());
        JLabel judul = Ui.label("DAFTAR TRANSAKSI", Theme.font(Font.BOLD, 14), Theme.INK);
        atas.add(judul, BorderLayout.WEST);
        JPanel aksi = Ui.transparan();
        aksi.setLayout(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tombolDetail.setEnabled(false);
        tombolBatal.setEnabled(false);
        tombolDetail.addActionListener(e -> lihatDetail());
        tombolBatal.addActionListener(e -> batalkan());
        aksi.add(tombolDetail);
        aksi.add(tombolBatal);
        atas.add(aksi, BorderLayout.EAST);
        kartu.add(atas, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        scroll.getViewport().setBackground(Theme.SURFACE);
        kartu.add(scroll, BorderLayout.CENTER);
        return kartu;
    }

    private void siapkanTabel() {
        tabel.setFont(Theme.font(Font.PLAIN, 12));
        tabel.setRowHeight(30);
        tabel.setShowGrid(false);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setFillsViewportHeight(true);
        tabel.setBackground(Theme.SURFACE);
        tabel.setForeground(Theme.INK);
        tabel.getTableHeader().setFont(Theme.mono(Font.BOLD, 9));
        tabel.getTableHeader().setBackground(Theme.BG);
        tabel.getTableHeader().setForeground(Theme.MUTED);
        tabel.getTableHeader().setPreferredSize(new Dimension(0, 30));
        tabel.getTableHeader().setReorderingAllowed(false);
        tabel.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        tabel.getColumnModel().getColumn(0).setPreferredWidth(110);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(140);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(160);
        tabel.getColumnModel().getColumn(3).setPreferredWidth(110);
        tabel.getColumnModel().getColumn(4).setPreferredWidth(90);
        tabel.getColumnModel().getColumn(5).setPreferredWidth(90);
        tabel.getColumnModel().getColumn(6).setPreferredWidth(100);

        tabel.getSelectionModel().addListSelectionListener(e -> perbaruiTombol());
    }

    public void muatUlang() {
        data.clear();
        data.addAll(service.getDaftarPemesanan());
        model.setRowCount(0);
        for (Pemesanan pesanan : data) {
            model.addRow(new Object[]{
                    pesanan.getKode(),
                    pesanan.getNamaPelanggan(),
                    pesanan.getFasilitas().getNama(),
                    Format.tanggal(pesanan.getTanggal()),
                    pesanan.getRentangJam(),
                    pesanan.getTotalFormat(),
                    pesanan.getStatus().getLabel()
            });
        }
        nilaiJumlah.setText(String.valueOf(data.size()));
        nilaiJam.setText(String.valueOf(service.getTotalJam()));
        nilaiBiaya.setText(Format.rupiah(service.getTotalBiaya()));
        perbaruiTombol();
    }

    private Pemesanan terpilih() {
        int baris = tabel.getSelectedRow();
        return baris >= 0 && baris < data.size() ? data.get(baris) : null;
    }

    private void perbaruiTombol() {
        Pemesanan pesanan = terpilih();
        tombolDetail.setEnabled(pesanan != null);
        tombolBatal.setEnabled(pesanan != null
                && pesanan.getStatus() == StatusPemesanan.TERKONFIRMASI
                && !pesanan.getTanggal().isBefore(LocalDate.now()));
    }

    private void lihatDetail() {
        Pemesanan pesanan = terpilih();
        if (pesanan != null) {
            main.tampilkanDetail(pesanan);
        }
    }

    private void batalkan() {
        Pemesanan pesanan = terpilih();
        if (pesanan == null) {
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(this,
                "Batalkan pemesanan " + pesanan.getKode() + "?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }
        if (service.batalkan(pesanan.getKode())) {
            muatUlang();
        }
    }
}
