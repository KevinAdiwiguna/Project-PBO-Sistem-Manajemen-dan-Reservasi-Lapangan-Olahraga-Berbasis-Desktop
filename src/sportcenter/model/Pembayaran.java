package sportcenter.model;

/** Kontrak pembayaran: setiap metode bayar punya kode, instruksi, dan total sendiri. */
public interface Pembayaran {

    String getKode();

    String getNama();

    String getDeskripsi();

    String getInstruksi();

    int hitungTotal(int subtotal);

    String getTujuan();
}
