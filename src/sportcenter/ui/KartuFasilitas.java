package sportcenter.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

import sportcenter.model.Fasilitas;
import sportcenter.util.Format;

/** Kartu ringkas satu fasilitas di katalog. */
public class KartuFasilitas extends KartuPanel {

    public KartuFasilitas(Fasilitas fasilitas, MainPanel main) {
        super(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(8, 8, 12, 8));
        setPreferredSize(new Dimension(250, 218));

        JPanel atas = new JPanel(new BorderLayout());
        atas.setBackground(fasilitas.getWarna());
        atas.setBorder(BorderFactory.createEmptyBorder(12, 12, 10, 12));
        atas.setPreferredSize(new Dimension(0, 82));
        JLabel ikon = Ui.label(fasilitas.getIkon(), Theme.font(Font.BOLD, 25), Color.WHITE);
        atas.add(ikon, BorderLayout.WEST);
        JPanel kanan = Ui.transparan();
        kanan.setLayout(new javax.swing.BoxLayout(kanan, javax.swing.BoxLayout.Y_AXIS));
        JLabel kategori = Ui.label(fasilitas.getKategori().getLabel(),
                Theme.mono(Font.BOLD, 9), new Color(255, 255, 255, 210));
        kategori.setAlignmentX(LEFT_ALIGNMENT);
        JLabel jam = Ui.label(fasilitas.getRentangJam() + " WITA",
                Theme.mono(Font.PLAIN, 9), Color.WHITE);
        jam.setAlignmentX(LEFT_ALIGNMENT);
        kanan.add(kategori);
        kanan.add(jam);
        atas.add(kanan, BorderLayout.SOUTH);

        JPanel isi = Ui.transparan();
        isi.setLayout(new BorderLayout(0, 5));
        isi.setBorder(BorderFactory.createEmptyBorder(9, 4, 0, 4));

        JLabel nama = Ui.label(fasilitas.getNama(), Theme.font(Font.BOLD, 14), Theme.INK);
        isi.add(nama, BorderLayout.NORTH);

        JLabel ket = new JLabel("<html><div style='width:210px'>"
                + fasilitas.getDeskripsi() + "</div></html>");
        ket.setFont(Theme.font(Font.PLAIN, 10));
        ket.setForeground(Theme.MUTED);
        isi.add(ket, BorderLayout.CENTER);

        JPanel bawah = Ui.transparan();
        bawah.setLayout(new BorderLayout());
        JLabel harga = Ui.label(Format.rupiah(fasilitas.getHargaPerJam()) + " / jam",
                Theme.font(Font.BOLD, 12), Theme.INK);
        bawah.add(harga, BorderLayout.WEST);
        Tombol pesan = Tombol.emas("PESAN");
        pesan.addActionListener(e -> main.bukaPemesanan(fasilitas));
        bawah.add(pesan, BorderLayout.EAST);
        isi.add(bawah, BorderLayout.SOUTH);
        add(isi, BorderLayout.CENTER);
        add(atas, BorderLayout.NORTH);
    }
}
