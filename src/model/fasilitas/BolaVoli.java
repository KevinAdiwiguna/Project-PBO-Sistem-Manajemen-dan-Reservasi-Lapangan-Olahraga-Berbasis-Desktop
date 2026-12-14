package sportcenter.model.fasilitas;

import java.awt.Color;

import sportcenter.model.Fasilitas;
import sportcenter.model.KategoriFasilitas;

/** Lapangan bola voli outdoor. */
public class BolaVoli extends Fasilitas {

    public BolaVoli() {
        super("voli", "Lapangan Bola Voli", KategoriFasilitas.OUTDOOR,
                7, 18,
                "Lapangan bola voli outdoor dengan net standar dan garis terawat.",
                new Color(0x266FB8),
                "Net voli", "Tiang net",
                "Garis lapangan", "Lampu lapangan");
    }

    @Override
    public String getIkon() {
        return "VL";
    }
}
