package sportcenter.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import sportcenter.model.Fasilitas;
import sportcenter.model.Pemesanan;
import sportcenter.service.SportCenterService;
import sportcenter.util.Format;

/** Halaman beranda: ringkasan, antrean pemesanan, dan arena unggulan. */
public class BerandaPanel extends JPanel {

    private final MainPanel main;
    private final SportCenterService service = SportCenterService.getInstance();
    private final DefaultTableModel modelAntrean = new DefaultTableModel(
            new Object[]{"Pelanggan", "Arena", "Tanggal", "Jam", "Kode"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabelAntrean = new JTable(modelAntrean);

    public BerandaPanel(MainPanel main) {
        this.main = main;
        setLayout(new BorderLayout());
        setBackground(Theme.BG);

        JPanel konten = new JPanel();
        konten.setLayout(new BoxLayout(konten, BoxLayout.Y_AXIS));
        konten.setBackground(Theme.BG);
        konten.setBorder(BorderFactory.createEmptyBorder(24, 28, 26, 28));

        JPanel info = Ui.transparan();
        info.setLayout(new GridLayout(1, 3, 12, 0));
        info.add(infoCard("ARENA", String.valueOf(service.getDaftarFasilitas().size()),
                "Siap dipesan setiap hari"));
        info.add(infoCard("TARIF", "Rp 10.000", "Sama untuk semua arena"));
        info.add(infoCard("OPERASIONAL", "07.00–22.00", "Waktu Indonesia Tengah"));
        info.setMaximumSize(new Dimension(Integer.MAX_VALUE, 86));
        konten.add(info);
        konten.add(Box.createVerticalStrut(18));

        konten.add(kartuAntrean());
        konten.add(Box.createVerticalStrut(24));

        JPanel bagian = Ui.transparan();
        bagian.setLayout(new BorderLayout());
        bagian.add(Ui.label("ARENA", Theme.font(Font.BOLD, 18), Theme.INK),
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
        konten.add(Ui.mono("TARIF SERAGAM  •  PEMBAYARAN SIMULASI", 9));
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

    private JPanel kartuAntrean() {
        KartuPanel kartu = new KartuPanel(new BorderLayout(0, 10));
        kartu.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel atas = Ui.transparan();
        atas.setLayout(new BorderLayout());
        atas.add(Ui.label("ANTREAN PEMESANAN", Theme.font(Font.BOLD, 14), Theme.INK),
                BorderLayout.WEST);
        atas.add(Ui.mono("URUT TANGGAL & JAM", 9), BorderLayout.EAST);
        kartu.add(atas, BorderLayout.NORTH);

        siapkanTabel();
        JScrollPane scroll = new JScrollPane(tabelAntrean);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        scroll.getViewport().setBackground(Theme.SURFACE);
        scroll.setPreferredSize(new Dimension(0, 180));
        kartu.add(scroll, BorderLayout.CENTER);
        kartu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));
        return kartu;
    }

    private void siapkanTabel() {
        tabelAntrean.setFont(Theme.font(Font.PLAIN, 12));
        tabelAntrean.setRowHeight(28);
        tabelAntrean.setShowGrid(false);
        tabelAntrean.setFillsViewportHeight(true);
        tabelAntrean.setBackground(Theme.SURFACE);
        tabelAntrean.setForeground(Theme.INK);
        tabelAntrean.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelAntrean.getTableHeader().setFont(Theme.mono(Font.BOLD, 9));
        tabelAntrean.getTableHeader().setBackground(Theme.BG);
        tabelAntrean.getTableHeader().setForeground(Theme.MUTED);
        tabelAntrean.getTableHeader().setPreferredSize(new Dimension(0, 28));
        tabelAntrean.getTableHeader().setReorderingAllowed(false);
        tabelAntrean.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        tabelAntrean.getColumnModel().getColumn(0).setPreferredWidth(150);
        tabelAntrean.getColumnModel().getColumn(1).setPreferredWidth(180);
        tabelAntrean.getColumnModel().getColumn(2).setPreferredWidth(120);
        tabelAntrean.getColumnModel().getColumn(3).setPreferredWidth(100);
        tabelAntrean.getColumnModel().getColumn(4).setPreferredWidth(120);
    }

    public void muatUlang() {
        modelAntrean.setRowCount(0);
        for (Pemesanan pesanan : service.getDaftarAntrean()) {
            modelAntrean.addRow(new Object[]{
                    pesanan.getNamaPelanggan(),
                    pesanan.getFasilitas().getNama(),
                    Format.tanggal(pesanan.getTanggal()),
                    pesanan.getRentangJam(),
                    pesanan.getKode()
            });
        }
    }
}
