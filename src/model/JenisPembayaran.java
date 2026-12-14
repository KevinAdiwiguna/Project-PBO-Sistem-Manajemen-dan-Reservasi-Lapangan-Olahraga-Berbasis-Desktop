package sportcenter.model;

/**
 * Pabrik metode pembayaran. UI cukup memilih enum, lalu meminta objek
 * {@link Pembayaran} yang sesuai.
 */
public enum JenisPembayaran {

    QRIS("QRIS", "QRIS / E-Wallet"),
    TRANSFER("TRANSFER", "Transfer Bank"),
    TUNAI("TUNAI", "Tunai di Loket");

    private final String kode;
    private final String label;

    JenisPembayaran(String kode, String label) {
        this.kode = kode;
        this.label = label;
    }

    public String getKode() {
        return kode;
    }

    public String getLabel() {
        return label;
    }

    public Pembayaran buat() {
        switch (this) {
            case QRIS:
                return new sportcenter.model.pembayaran.PembayaranQris();
            case TRANSFER:
                return new sportcenter.model.pembayaran.PembayaranTransfer();
            case TUNAI:
            default:
                return new sportcenter.model.pembayaran.PembayaranTunai();
        }
    }

    public static JenisPembayaran dariKode(String kode) {
        for (JenisPembayaran jenis : values()) {
            if (jenis.kode.equalsIgnoreCase(kode)) {
                return jenis;
            }
        }
        return QRIS;
    }
}
