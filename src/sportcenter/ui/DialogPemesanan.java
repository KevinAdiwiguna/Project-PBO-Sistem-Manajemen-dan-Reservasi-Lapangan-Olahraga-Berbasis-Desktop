package sportcenter.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import sportcenter.model.Fasilitas;
import sportcenter.model.JenisPembayaran;
import sportcenter.model.Pembayaran;
import sportcenter.model.Pemesanan;
import sportcenter.service.SlotTidakTersediaException;
import sportcenter.service.SportCenterService;
import sportcenter.util.Format;

/** Dialog untuk mengisi nama pelanggan, jadwal, dan metode pembayaran. */
public class DialogPemesanan extends JDialog {

    private final SportCenterService service = SportCenterService.getInstance();
    private final Fasilitas fasilitas;
    private final JTextField kolomNama = new JTextField();
    private final JComboBox<String> comboTanggal = new JComboBox<>();
    private final JComboBox<String> comboJam = new JComboBox<>();
    private final JComboBox<String> comboDurasi = new JComboBox<>(
            new String[]{"1 jam", "2 jam", "3 jam", "4 jam"});
    private final JComboBox<String> comboMetode = new JComboBox<>();
    private final JLabel labelInfo = Ui.kecil("");
    private final JLabel labelError = Ui.label(" ", Theme.font(Font.PLAIN, 11), Theme.RED);
    private final JLabel labelTotal = Ui.label("", Theme.font(Font.BOLD, 20), Theme.INK);
    private final JLabel labelMetode = new JLabel();
    private final LocalDate[] tanggal = new LocalDate[7];
    private final List<Integer> jamTersedia = new ArrayList<>();
    private Pemesanan pemesanan;

    public DialogPemesanan(Window owner, Fasilitas fasilitas) {
        super(owner, "Pemesanan " + fasilitas.getNama(), ModalityType.APPLICATION_MODAL);
        this.fasilitas = fasilitas;
        setSize(590, 560);
        setResizable(false);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.SURFACE);

        add(buatHeader(), BorderLayout.NORTH);
        add(buatForm(), BorderLayout.CENTER);
        add(buatTombol(), BorderLayout.SOUTH);

        Ui.gayaField(kolomNama);
        kolomNama.setPreferredSize(new Dimension(320, 34));
        isiTanggal();
        isiMetode();
        comboTanggal.addActionListener(e -> muatJam(true));
        comboDurasi.addActionListener(e -> muatJam(true));
        comboMetode.addActionListener(e -> perbaruiMetode());
        muatJam(false);
        perbaruiMetode();
    }

    public Pemesanan getPemesanan() {
        return pemesanan;
    }

    private JPanel buatHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(fasilitas.getWarna());
        header.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        JLabel ikon = Ui.label(fasilitas.getIkon(), Theme.font(Font.BOLD, 28), Color.WHITE);
        header.add(ikon, BorderLayout.WEST);

        JPanel tengah = Ui.transparan();
        tengah.setLayout(new BoxLayout(tengah, BoxLayout.Y_AXIS));
        JLabel nama = Ui.label(fasilitas.getNama(), Theme.font(Font.BOLD, 17), Color.WHITE);
        JLabel info = Ui.label(fasilitas.getKategori().getLabel() + "  •  "
                        + fasilitas.getRentangJam() + " WITA",
                Theme.mono(Font.PLAIN, 10), new Color(255, 255, 255, 210));
        tengah.add(nama);
        tengah.add(info);
        header.add(tengah, BorderLayout.CENTER);

        JLabel harga = Ui.label(Format.rupiah(fasilitas.getHargaPerJam()) + " / jam",
                Theme.font(Font.BOLD, 13), Color.WHITE);
        header.add(harga, BorderLayout.EAST);
        return header;
    }

    private JPanel buatForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Theme.SURFACE);
        form.setBorder(BorderFactory.createEmptyBorder(16, 20, 8, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 0, 4, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        int baris = 0;
        tambahBaris(form, gbc, baris++, "NAMA PELANGGAN", kolomNama);
        tambahBaris(form, gbc, baris++, "TANGGAL", comboTanggal);
        tambahBaris(form, gbc, baris++, "JAM MULAI", comboJam);
        tambahBaris(form, gbc, baris++, "DURASI", comboDurasi);

        gbc.gridy = baris++;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        form.add(labelInfo, gbc);

        tambahBaris(form, gbc, baris++, "METODE BAYAR", comboMetode);

        gbc.gridy = baris++;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        labelMetode.setFont(Theme.font(Font.PLAIN, 10));
        labelMetode.setForeground(Theme.MUTED);
        form.add(labelMetode, gbc);

        gbc.gridy = baris++;
        form.add(labelError, gbc);

        gbc.gridy = baris++;
        gbc.weightx = 1;
        JPanel total = new JPanel(new BorderLayout());
        total.setBackground(Theme.NAVY);
        total.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        total.add(Ui.label("TOTAL BAYAR", Theme.mono(Font.BOLD, 9), Color.LIGHT_GRAY),
                BorderLayout.WEST);
        total.add(labelTotal, BorderLayout.EAST);
        labelTotal.setForeground(Theme.GOLD);
        form.add(total, gbc);

        gbc.gridy = baris++;
        JTextArea catatan = new JTextArea("Pembayaran masih berupa simulasi untuk "
                + "kebutuhan project. Slot langsung terkunci setelah pembayaran selesai.");
        catatan.setEditable(false);
        catatan.setFocusable(false);
        catatan.setLineWrap(true);
        catatan.setWrapStyleWord(true);
        catatan.setFont(Theme.font(Font.PLAIN, 9));
        catatan.setForeground(Theme.MUTED_SOFT);
        catatan.setBackground(Theme.SURFACE);
        catatan.setBorder(null);
        catatan.setRows(2);
        form.add(catatan, gbc);

        gbc.gridy = baris + 1;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.weighty = 1;
        gbc.fill = GridBagConstraints.BOTH;
        form.add(Box.createVerticalGlue(), gbc);
        return form;
    }

    private void tambahBaris(JPanel form, GridBagConstraints gbc, int baris,
                             String label, Component komponen) {
        gbc.gridy = baris;
        gbc.gridx = 0;
        gbc.weightx = 0;
        gbc.gridwidth = 1;
        form.add(Ui.mono(label, 9), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        form.add(komponen, gbc);
    }

    private JPanel buatTombol() {
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        bawah.setBackground(Theme.BG);
        bawah.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER));
        Tombol batal = new Tombol("Batal", Theme.BG, Theme.MUTED);
        batal.addActionListener(e -> dispose());
        Tombol pesan = Tombol.emas("LANJUT BAYAR");
        pesan.addActionListener(e -> pesan());
        bawah.add(batal);
        bawah.add(pesan);
        getRootPane().setDefaultButton(pesan);
        return bawah;
    }

    private void isiTanggal() {
        LocalDate awal = LocalDate.now();
        for (int i = 0; i < 7; i++) {
            tanggal[i] = awal.plusDays(i);
            comboTanggal.addItem(Format.tanggalPanjang(tanggal[i]));
        }
        Ui.gayaCombo(comboTanggal);
        Ui.gayaCombo(comboJam);
        Ui.gayaCombo(comboDurasi);
        Ui.gayaCombo(comboMetode);
        comboTanggal.setPreferredSize(new Dimension(320, 34));
        comboJam.setPreferredSize(new Dimension(320, 34));
        comboDurasi.setPreferredSize(new Dimension(320, 34));
        comboMetode.setPreferredSize(new Dimension(320, 34));
    }

    private void isiMetode() {
        for (JenisPembayaran jenis : JenisPembayaran.values()) {
            comboMetode.addItem(jenis.getLabel());
        }
    }

    private void muatJam(boolean pertahankanPilihan) {
        int jamLama = jamDipilih();
        LocalDate dipilih = tanggal[Math.max(0, comboTanggal.getSelectedIndex())];
        int durasi = comboDurasi.getSelectedIndex() + 1;
        jamTersedia.clear();
        jamTersedia.addAll(service.getJamTersedia(fasilitas, dipilih, durasi));

        comboJam.removeAllItems();
        for (int jam : jamTersedia) {
            comboJam.addItem(Format.jam(jam));
        }
        if (jamTersedia.isEmpty()) {
            comboJam.addItem("Tidak ada slot");
            comboJam.setEnabled(false);
            labelError.setText("Tidak ada slot untuk pilihan ini. Coba tanggal atau durasi lain.");
        } else {
            comboJam.setEnabled(true);
            labelError.setText(" ");
            if (pertahankanPilihan && jamTersedia.contains(jamLama)) {
                comboJam.setSelectedIndex(jamTersedia.indexOf(jamLama));
            }
        }

        List<Integer> terisi = service.getJamTerisi(fasilitas, dipilih);
        if (terisi.isEmpty()) {
            labelInfo.setText("Belum ada slot terisi pada tanggal ini.");
        } else {
            StringBuilder teks = new StringBuilder("Sudah terisi: ");
            for (int i = 0; i < terisi.size(); i++) {
                if (i > 0) {
                    teks.append(", ");
                }
                teks.append(Format.jam(terisi.get(i)));
            }
            labelInfo.setText(teks.toString());
        }
        perbaruiTotal();
    }

    private int jamDipilih() {
        int indeks = comboJam.getSelectedIndex();
        if (indeks < 0 || indeks >= jamTersedia.size()) {
            return -1;
        }
        return jamTersedia.get(indeks);
    }

    private void perbaruiMetode() {
        JenisPembayaran jenis = JenisPembayaran.values()[
                Math.max(0, comboMetode.getSelectedIndex())];
        Pembayaran pembayaran = jenis.buat();
        labelMetode.setText(pembayaran.getNama() + " — " + pembayaran.getDeskripsi());
        perbaruiTotal();
    }

    private void perbaruiTotal() {
        int durasi = comboDurasi.getSelectedIndex() + 1;
        labelTotal.setText(Format.rupiah(fasilitas.hitungBiaya(durasi)));
    }

    private void pesan() {
        String nama = kolomNama.getText().trim();
        if (nama.isEmpty()) {
            labelError.setText("Nama pelanggan belum diisi.");
            kolomNama.requestFocusInWindow();
            return;
        }
        int jam = jamDipilih();
        if (jam < 0) {
            labelError.setText("Pilih jam mulai terlebih dahulu.");
            return;
        }
        LocalDate dipilih = tanggal[comboTanggal.getSelectedIndex()];
        int durasi = comboDurasi.getSelectedIndex() + 1;
        try {
            service.validasi(fasilitas, dipilih, jam, durasi);
        } catch (SlotTidakTersediaException ex) {
            labelError.setText(ex.getMessage());
            muatJam(false);
            return;
        }

        JenisPembayaran jenis = JenisPembayaran.values()[comboMetode.getSelectedIndex()];
        DialogPembayaran dialog = new DialogPembayaran(this, fasilitas, nama, dipilih,
                jam, durasi, jenis.buat());
        dialog.setVisible(true);
        if (dialog.getPemesanan() != null) {
            pemesanan = dialog.getPemesanan();
            dispose();
        } else {
            muatJam(false);
        }
    }
}
