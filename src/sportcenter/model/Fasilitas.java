package sportcenter.model;

import java.awt.Color;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Kelas abstrak untuk semua arena Sport Center.
 * Setiap arena wajib memiliki ikon sendiri (contoh penerapan abstract method).
 */
public abstract class Fasilitas implements DapatDipesan {

    public static final int TARIF_PER_JAM = 10_000;

    private final String id;
    private final String nama;
    private final KategoriFasilitas kategori;
    private final int jamBuka;
    private final int jamTutup;
    private final String deskripsi;
    private final Color warna;
    private final String[] fasilitasTambahan;

    protected Fasilitas(String id, String nama, KategoriFasilitas kategori,
                        int jamBuka, int jamTutup, String deskripsi, Color warna,
                        String... fasilitasTambahan) {
        this.id = id;
        this.nama = nama;
        this.kategori = kategori;
        this.jamBuka = jamBuka;
        this.jamTutup = jamTutup;
        this.deskripsi = deskripsi;
        this.warna = warna;
        this.fasilitasTambahan = fasilitasTambahan;
    }

    /** Ikon teks singkat khas setiap arena, misalnya "BT" untuk bulu tangkis. */
    public abstract String getIkon();

    @Override
    public boolean tersedia(LocalDate tanggal, int jamMulai, int durasi) {
        if (tanggal == null || durasi < 1) {
            return false;
        }
        if (tanggal.isBefore(LocalDate.now())) {
            return false;
        }
        if (jamMulai < jamBuka || jamMulai + durasi > jamTutup) {
            return false;
        }
        return !tanggal.equals(LocalDate.now())
                || jamMulai > LocalTime.now().getHour();
    }

    @Override
    public int getHargaPerJam() {
        return TARIF_PER_JAM;
    }

    public int hitungBiaya(int durasi) {
        return TARIF_PER_JAM * Math.max(1, durasi);
    }

    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public KategoriFasilitas getKategori() {
        return kategori;
    }

    public int getJamBuka() {
        return jamBuka;
    }

    public int getJamTutup() {
        return jamTutup;
    }

    public String getRentangJam() {
        return String.format("%02d:00 – %02d:00", jamBuka, jamTutup);
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public Color getWarna() {
        return warna;
    }

    public String[] getFasilitasTambahan() {
        return fasilitasTambahan.clone();
    }

    @Override
    public String toString() {
        return nama;
    }
}
