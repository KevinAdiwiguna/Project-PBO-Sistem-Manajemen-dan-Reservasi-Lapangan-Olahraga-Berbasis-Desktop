package sportcenter.model;

/**
 * Kontrak dasar untuk semua fasilitas yang dapat dipesan.
 * Implementasi ini yang membuat Sport Center bisa memperlakukan semua arena
 * secara seragam (polimorfisme).
 */
public interface DapatDipesan {

    /** Apakah fasilitas buka dan bisa dipesan pada tanggal, jam, dan durasi tersebut. */
    boolean tersedia(java.time.LocalDate tanggal, int jamMulai, int durasi);

    /** Tarif sewa per jam. */
    int getHargaPerJam();
}
