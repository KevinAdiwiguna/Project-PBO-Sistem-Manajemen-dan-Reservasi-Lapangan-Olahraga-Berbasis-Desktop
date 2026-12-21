package sportcenter.model.fasilitas;

import java.awt.Color;

import sportcenter.model.Fasilitas;
import sportcenter.model.KategoriFasilitas;

/** Lapangan bulu tangkis indoor. */
public class BuluTangkis extends Fasilitas {

    public BuluTangkis() {
        super("badminton", "Lapangan Bulu Tangkis", KategoriFasilitas.INDOOR,
                7, 22,
                "Lapangan indoor dengan karpet vinyl standar BWF dan lampu anti-silau.",
                new Color(0x1E6B4F),
                "Net standar turnamen", "Lampu anti-silau",
                "Kursi istirahat", "Sewa raket di loket");
    }

    @Override
    public String getIkon() {
        return "BT";
    }
}
