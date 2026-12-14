package sportcenter.model.fasilitas;

import java.awt.Color;

import sportcenter.model.Fasilitas;
import sportcenter.model.KategoriFasilitas;

/** Lapangan sepak bola. */
public class SepakBola extends Fasilitas {

    public SepakBola() {
        super("sepak-bola", "Lapangan Sepak Bola", KategoriFasilitas.OUTDOOR,
                7, 18,
                "Lapangan sepak bola dengan rumput alami dan gawang standar.",
                new Color(0x2C8A48),
                "Gawang standar", "Rumput alami",
                "Ruang ganti", "Parkir");
    }

    @Override
    public String getIkon() {
        return "SB";
    }
}
