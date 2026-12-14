package sportcenter.model.fasilitas;

import java.awt.Color;

import sportcenter.model.Fasilitas;
import sportcenter.model.KategoriFasilitas;

/** Kolam renang. */
public class KolamRenang extends Fasilitas {

    public KolamRenang() {
        super("kolam-renang", "Kolam Renang", KategoriFasilitas.AIR,
                8, 18,
                "Kolam renang outdoor dengan lintasan terpisah dan lifeguard.",
                new Color(0x0C7D95),
                "Lintasan renang", "Lifeguard",
                "Kamar bilas", "Loker");
    }

    @Override
    public String getIkon() {
        return "KR";
    }
}
