package sportcenter.model.fasilitas;

import java.awt.Color;

import sportcenter.model.Fasilitas;
import sportcenter.model.KategoriFasilitas;

/** Lapangan pickleball. */
public class Pickleball extends Fasilitas {

    public Pickleball() {
        super("pickleball", "Lapangan Pickleball", KategoriFasilitas.OUTDOOR,
                7, 18,
                "Lapangan pickleball dengan permukaan keras dan net rendah.",
                new Color(0x14706A),
                "Net pickleball", "Garis kitchen",
                "Hard court", "Sewa paddle");
    }

    @Override
    public String getIkon() {
        return "PB";
    }
}
