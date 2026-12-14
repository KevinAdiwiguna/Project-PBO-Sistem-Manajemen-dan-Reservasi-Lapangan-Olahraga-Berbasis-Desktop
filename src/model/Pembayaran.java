package sportcenter.model;

import java.awt.Color;

/**
 * Interface strategi pembayaran. Setiap metode pembayaran punya aturan,
 * instruksi, dan tampilannya sendiri.
 */
public interface Pembayaran {

    String getKode();

    String getNama();

    String getDeskripsi();

    String getInstruksi();

    int hitungTotal(int subtotal);

    Color getWarna();

    /** Label tambahan di layar pembayaran (mis. nomor VA / loket). */
    String getTujuan();
}
