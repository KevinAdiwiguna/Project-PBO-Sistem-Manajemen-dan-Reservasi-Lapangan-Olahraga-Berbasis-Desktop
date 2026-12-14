package sportcenter.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

import sportcenter.util.Format;

/** Satu transaksi pemesanan lapangan. */
public class Pemesanan {

    private final String kode;
    private final Fasilitas fasilitas;
    private final LocalDate tanggal;
    private final int jamMulai;
    private final int durasi;
    private final int total;
    private final Pembayaran pembayaran;
    private final LocalDateTime dibuat;
    private StatusPemesanan status;

    public Pemesanan(String kode, Fasilitas fasilitas, LocalDate tanggal,
                     int jamMulai, int durasi, Pembayaran pembayaran,
                     LocalDateTime dibuat, StatusPemesanan status) {
        this(kode, fasilitas, tanggal, jamMulai, durasi,
                pembayaran.hitungTotal(fasilitas.hitungBiaya(durasi)),
                pembayaran, dibuat, status);
    }

    /** Dipakai saat membaca ulang data dari database agar total lama tetap sama. */
    public Pemesanan(String kode, Fasilitas fasilitas, LocalDate tanggal,
                     int jamMulai, int durasi, int total,
                     Pembayaran pembayaran, LocalDateTime dibuat,
                     StatusPemesanan status) {
        this.kode = kode;
        this.fasilitas = fasilitas;
        this.tanggal = tanggal;
        this.jamMulai = jamMulai;
        this.durasi = durasi;
        this.total = total;
        this.pembayaran = pembayaran;
        this.dibuat = dibuat;
        this.status = status;
    }

    public String getKode() {
        return kode;
    }

    public Fasilitas getFasilitas() {
        return fasilitas;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public int getJamMulai() {
        return jamMulai;
    }

    public int getJamSelesai() {
        return jamMulai + durasi;
    }

    public int getDurasi() {
        return durasi;
    }

    public String getRentangJam() {
        return Format.jam(jamMulai) + " – " + Format.jam(getJamSelesai());
    }

    public int getTotal() {
        return total;
    }

    public String getTotalFormat() {
        return Format.rupiah(total);
    }

    public Pembayaran getPembayaran() {
        return pembayaran;
    }

    public LocalDateTime getDibuat() {
        return dibuat;
    }

    public StatusPemesanan getStatus() {
        return status;
    }

    public void setStatus(StatusPemesanan status) {
        this.status = status;
    }

    /** Apakah pemesanan ini menempati slot yang sama. */
    public boolean bentrok(LocalDate tanggalLain, int jamLain, int durasiLain) {
        if (!status.aktif() || !tanggal.equals(tanggalLain)) {
            return false;
        }
        int selesaiLain = jamLain + durasiLain;
        return jamMulai < selesaiLain && jamLain < getJamSelesai();
    }

    public boolean menempatiJam(LocalDate tanggalLain, int jam) {
        return status.aktif()
                && tanggal.equals(tanggalLain)
                && jam >= jamMulai
                && jam < getJamSelesai();
    }

    public String getWaktuDibuat() {
        return Format.lengkap(dibuat);
    }

    @Override
    public String toString() {
        return kode + " • " + fasilitas.getNama() + " • "
                + Format.tanggal(tanggal) + " " + getRentangJam();
    }
}
