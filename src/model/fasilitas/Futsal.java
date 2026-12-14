package sportcenter.model.fasilitas;

import java.awt.Color;

import sportcenter.model.Fasilitas;
import sportcenter.model.KategoriFasilitas;

/** Lapangan futsal indoor. */
public class Futsal extends Fasilitas {

    public Futsal() {
        super("futsal", "Lapangan Futsal", KategoriFasilitas.INDOOR,
                7, 18,
                "Lapangan futsal indoor dengan permukaan vinyl anti-slip dan gawang standar.",
                new Color(0x0F6B80),
                "Vinyl anti-slip", "Gawang standar",
                "Ruang ganti", "Papan skor");
    }

    @Override
    public String getIkon() {
        return "FS";
    }
}
