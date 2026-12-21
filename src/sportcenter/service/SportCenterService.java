package sportcenter.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import sportcenter.db.BasisData;
import sportcenter.model.Fasilitas;
import sportcenter.model.Pembayaran;
import sportcenter.model.Pemesanan;
import sportcenter.model.StatusPemesanan;
import sportcenter.model.fasilitas.Basket;
import sportcenter.model.fasilitas.BolaVoli;
import sportcenter.model.fasilitas.BuluTangkis;
import sportcenter.model.fasilitas.Futsal;
import sportcenter.model.fasilitas.Pickleball;
import sportcenter.model.fasilitas.SepakBola;
import sportcenter.model.fasilitas.Tenis;

/**
 * Pusat data aplikasi (singleton).
 *
 * Katalog arena tetap dibuat dari subclass Java supaya materi inheritance
 * terlihat jelas. Seluruh transaksi disimpan di SQLite melalui
 * {@link BasisData}, sehingga riwayat tidak hilang saat aplikasi ditutup
 * dan bisa dibaca instance lain.
 */
public final class SportCenterService {

    private static final SportCenterService INSTANCE = new SportCenterService();

    private final List<Fasilitas> daftarFasilitas = new ArrayList<>();

    private SportCenterService() {
        BasisData.siapkan();

        daftarFasilitas.add(new BuluTangkis());
        daftarFasilitas.add(new Basket());
        daftarFasilitas.add(new BolaVoli());
        daftarFasilitas.add(new Futsal());
        daftarFasilitas.add(new Pickleball());
        daftarFasilitas.add(new SepakBola());
        daftarFasilitas.add(new Tenis(1));
        daftarFasilitas.add(new Tenis(2));

        BasisData.semaiFasilitas(daftarFasilitas);
        BasisData.semaiContoh(daftarFasilitas);
    }

    public static SportCenterService getInstance() {
        return INSTANCE;
    }

    public List<Fasilitas> getDaftarFasilitas() {
        return Collections.unmodifiableList(daftarFasilitas);
    }

    public synchronized List<Pemesanan> getDaftarPemesanan() {
        return BasisData.muatPemesanan(petaFasilitas());
    }

    /** Semua pemesanan terkonfirmasi yang belum lewat, urut tanggal dan jam. */
    public synchronized List<Pemesanan> getDaftarAntrean() {
        return BasisData.muatAntrean(petaFasilitas());
    }

    /** Jam mulai yang masih bisa dipesan untuk durasi tertentu. */
    public synchronized List<Integer> getJamTersedia(Fasilitas fasilitas,
                                                     LocalDate tanggal,
                                                     int durasi) {
        List<Integer> hasil = new ArrayList<>();
        if (fasilitas == null || tanggal == null || durasi < 1) {
            return hasil;
        }
        if (tanggal.isBefore(LocalDate.now())) {
            return hasil;
        }
        for (int jam = fasilitas.getJamBuka();
             jam + durasi <= fasilitas.getJamTutup(); jam++) {
            if (tanggal.equals(LocalDate.now())
                    && jam <= LocalTime.now().getHour()) {
                continue;
            }
            if (!BasisData.adaBentrok(fasilitas.getId(), tanggal, jam, durasi)) {
                hasil.add(jam);
            }
        }
        return hasil;
    }

    /** Jam yang sudah dipesan, untuk ditampilkan sebagai informasi. */
    public synchronized List<Integer> getJamTerisi(Fasilitas fasilitas,
                                                   LocalDate tanggal) {
        if (fasilitas == null || tanggal == null) {
            return new ArrayList<>();
        }
        return BasisData.jamTerisi(fasilitas.getId(), tanggal);
    }

    public synchronized void validasi(Fasilitas fasilitas, LocalDate tanggal,
                                      int jamMulai, int durasi)
            throws SlotTidakTersediaException {
        if (fasilitas == null) {
            throw new SlotTidakTersediaException("Fasilitas tidak ditemukan.");
        }
        if (tanggal == null || tanggal.isBefore(LocalDate.now())) {
            throw new SlotTidakTersediaException("Tanggal sudah lewat.");
        }
        if (durasi < 1) {
            throw new SlotTidakTersediaException("Durasi minimal 1 jam.");
        }
        if (jamMulai < fasilitas.getJamBuka()
                || jamMulai + durasi > fasilitas.getJamTutup()) {
            throw new SlotTidakTersediaException("Di luar jam operasional "
                    + fasilitas.getRentangJam() + ".");
        }
        if (!fasilitas.tersedia(tanggal, jamMulai, durasi)) {
            throw new SlotTidakTersediaException("Jam tersebut sudah lewat.");
        }
        if (BasisData.adaBentrok(fasilitas.getId(), tanggal, jamMulai, durasi)) {
            throw new SlotTidakTersediaException(
                    "Slot sudah dipesan. Silakan pilih jam lain.");
        }
    }

    public synchronized Pemesanan pesan(Fasilitas fasilitas, String namaPelanggan,
                                        LocalDate tanggal, int jamMulai,
                                        int durasi, Pembayaran pembayaran)
            throws SlotTidakTersediaException {
        if (namaPelanggan == null || namaPelanggan.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama pelanggan wajib diisi.");
        }
        validasi(fasilitas, tanggal, jamMulai, durasi);
        return BasisData.simpanPemesanan(fasilitas, namaPelanggan.trim(), tanggal,
                jamMulai, durasi, pembayaran);
    }

    public synchronized boolean batalkan(String kode) {
        return BasisData.ubahStatus(kode, StatusPemesanan.DIBATALKAN);
    }

    public synchronized int getTotalBiaya() {
        return BasisData.statistik()[2];
    }

    public synchronized int getTotalJam() {
        return BasisData.statistik()[1];
    }

    private Map<String, Fasilitas> petaFasilitas() {
        Map<String, Fasilitas> peta = new HashMap<>();
        for (Fasilitas fasilitas : daftarFasilitas) {
            peta.put(fasilitas.getId(), fasilitas);
        }
        return peta;
    }
}
