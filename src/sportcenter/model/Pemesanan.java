package sportcenter.model;

import java.time.LocalDate;

import sportcenter.util.Format;

/** Satu transaksi pemesanan lapangan. */
public class Pemesanan {

    private final String kode;
    private final String namaPelanggan;
    private final Fasilitas fasilitas;
    private final LocalDate tanggal;
    private final int jamMulai;
    private final int durasi;
    private final int total;
    private final Pembayaran pembayaran;
    private final StatusPemesanan status;

    public Pemesanan(String kode, String namaPelanggan, Fasilitas fasilitas,
                     LocalDate tanggal, int jamMulai, int durasi,
                     Pembayaran pembayaran, StatusPemesanan status) {
        this(kode, namaPelanggan, fasilitas, tanggal, jamMulai, durasi,
                pembayaran.hitungTotal(fasilitas.hitungBiaya(durasi)),
                pembayaran, status);
    }

    /** Dipakai saat membaca ulang data dari database agar total lama tetap sama. */
    public Pemesanan(String kode, String namaPelanggan, Fasilitas fasilitas,
                     LocalDate tanggal, int jamMulai, int durasi, int total,
                     Pembayaran pembayaran, StatusPemesanan status) {
        this.kode = kode;
        this.namaPelanggan = namaPelanggan;
        this.fasilitas = fasilitas;
        this.tanggal = tanggal;
        this.jamMulai = jamMulai;
        this.durasi = durasi;
        this.total = total;
        this.pembayaran = pembayaran;
        this.status = status;
    }

    public String getKode() {
        return kode;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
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

    public int getDurasi() {
        return durasi;
    }

    public String getRentangJam() {
        return Format.jam(jamMulai) + " – " + Format.jam(jamMulai + durasi);
    }

    public String getTotalFormat() {
        return Format.rupiah(total);
    }

    public Pembayaran getPembayaran() {
        return pembayaran;
    }

    public StatusPemesanan getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return kode + " • " + namaPelanggan + " • " + fasilitas.getNama()
                + " • " + Format.tanggal(tanggal) + " " + getRentangJam();
    }
}
