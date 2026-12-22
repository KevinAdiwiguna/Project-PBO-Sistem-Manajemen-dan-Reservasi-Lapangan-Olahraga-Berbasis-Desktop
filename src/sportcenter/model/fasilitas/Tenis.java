package sportcenter.model.fasilitas;

import java.awt.Color;

import sportcenter.model.Fasilitas;
import sportcenter.model.KategoriFasilitas;

/** Lapangan tenis. Satu kelas dipakai untuk Tenis 1 dan Tenis 2. */
public class Tenis extends Fasilitas {

    private final int nomor;

    public Tenis(int nomor) {
        super("tenis-" + nomor, "Lapangan Tenis " + nomor,
                KategoriFasilitas.OUTDOOR, 7, 18,
                "Lapangan tenis hard court dengan lampu penerangan.",
                new Color(0x2A6CB4),
                "Net tenis", "Lampu lapangan",
                "Bangku pemain", "Sewa raket");
        this.nomor = nomor;
    }

    public int getNomor() {
        return nomor;
    }

    @Override
    public String getIkon() {
        return "T" + nomor;
    }
}
