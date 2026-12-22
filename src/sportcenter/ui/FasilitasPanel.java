package sportcenter.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

import sportcenter.model.Fasilitas;
import sportcenter.service.SportCenterService;

/** Katalog seluruh arena. */
public class FasilitasPanel extends JPanel {

    public FasilitasPanel(MainPanel main) {
        setLayout(new BorderLayout());
        setBackground(Theme.BG);

        JPanel konten = new JPanel();
        konten.setLayout(new BoxLayout(konten, BoxLayout.Y_AXIS));
        konten.setBackground(Theme.BG);
        konten.setBorder(BorderFactory.createEmptyBorder(24, 28, 26, 28));

        JLabel kecil = Ui.mono("KATALOG ARENA  •  TARIF SERAGAM", 9);
        kecil.setForeground(Theme.BLUE);
        kecil.setAlignmentX(LEFT_ALIGNMENT);
        JLabel judul = Ui.label("ARENA", Theme.font(Font.BOLD, 26), Theme.INK);
        judul.setAlignmentX(LEFT_ALIGNMENT);
        JLabel sub = Ui.kecil("Pilih arena, lalu tentukan tanggal dan jam bermain.");
        sub.setAlignmentX(LEFT_ALIGNMENT);
        konten.add(kecil);
        konten.add(judul);
        konten.add(sub);
        konten.add(Box.createVerticalStrut(14));

        JPanel info = Ui.transparan();
        info.setLayout(new BorderLayout());
        info.add(Ui.mono("SEMUA ARENA  •  DURASI KELIPATAN 1 JAM  •  "
                + "PEMBAYARAN SIMULASI", 9), BorderLayout.WEST);
        info.setAlignmentX(LEFT_ALIGNMENT);
        info.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));
        konten.add(info);
        konten.add(Box.createVerticalStrut(12));

        List<Fasilitas> daftar = SportCenterService.getInstance().getDaftarFasilitas();
        JPanel grid = Ui.transparan();
        grid.setLayout(new GridLayout(0, 3, 12, 12));
        grid.setAlignmentX(LEFT_ALIGNMENT);
        for (Fasilitas fasilitas : daftar) {
            grid.add(new KartuFasilitas(fasilitas, main));
        }
        int baris = (daftar.size() + 2) / 3;
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                baris * 218 + (baris - 1) * 12));
        konten.add(grid);
        konten.add(Box.createVerticalGlue());
        add(Ui.gulir(konten), BorderLayout.CENTER);
    }
}
