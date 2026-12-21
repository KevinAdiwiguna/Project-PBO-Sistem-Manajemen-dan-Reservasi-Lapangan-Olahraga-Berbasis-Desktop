package sportcenter.model.fasilitas;

import java.awt.Color;

import sportcenter.model.Fasilitas;
import sportcenter.model.KategoriFasilitas;

/** Lapangan basket outdoor. */
public class Basket extends Fasilitas {

    public Basket() {
        super("basket", "Lapangan Basket", KategoriFasilitas.OUTDOOR,
                7, 18,
                "Lapangan basket hard court dengan ring dan papan standar.",
                new Color(0xB05A22),
                "Ring standar", "Lampu lapangan",
                "Net basket", "Area tunggu");
    }

    @Override
    public String getIkon() {
        return "BS";
    }
}
