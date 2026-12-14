package sportcenter.model;

/** Status perjalanan sebuah pemesanan. */
public enum StatusPemesanan {

    MENUNGGU("MENUNGGU", "Menunggu pembayaran"),
    TERKONFIRMASI("TERKONFIRMASI", "Terkonfirmasi"),
    SELESAI("SELESAI", "Selesai"),
    DIBATALKAN("DIBATALKAN", "Dibatalkan");

    private final String kode;
    private final String label;

    StatusPemesanan(String kode, String label) {
        this.kode = kode;
        this.label = label;
    }

    public String getKode() {
        return kode;
    }

    public String getLabel() {
        return label;
    }

    public boolean aktif() {
        return this == MENUNGGU || this == TERKONFIRMASI;
    }

    public static StatusPemesanan dariKode(String kode) {
        for (StatusPemesanan status : values()) {
            if (status.kode.equalsIgnoreCase(kode)) {
                return status;
            }
        }
        return TERKONFIRMASI;
    }
}
