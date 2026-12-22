package sportcenter.db;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import sportcenter.model.Fasilitas;
import sportcenter.model.JenisPembayaran;
import sportcenter.model.Pembayaran;
import sportcenter.model.Pemesanan;
import sportcenter.model.StatusPemesanan;

/**
 * Lapisan database SQLite.
 *
 * Semua SQL aplikasi dikumpulkan di class ini supaya class service dan UI
 * tidak perlu tahu detail tabel. File database ada di data/sportcenter.db
 * dan dibuat otomatis pada saat aplikasi pertama kali dijalankan.
 */
public final class BasisData {

    public static final String BERKAS = "data/sportcenter.db";
    private static final String URL = "jdbc:sqlite:" + BERKAS;

    private static boolean siap;

    private BasisData() {
    }

    /** Membuat folder, membuka driver, lalu membuat tabel bila belum ada. */
    public static synchronized void siapkan() {
        if (siap) {
            return;
        }
        try {
            Path folder = Paths.get("data");
            Files.createDirectories(folder);
            Class.forName("org.sqlite.JDBC");
        } catch (Exception e) {
            throw new IllegalStateException(
                    "Driver SQLite tidak ditemukan. Pastikan lib/sqlite-jdbc-*.jar "
                            + "ada dan ikut di classpath.", e);
        }
        try (Connection c = buka()) {
            // Database versi lama masih punya login (tabel pengguna). Karena
            // data hanya contoh, skema lama dibuat ulang mengikuti versi baru.
            if (kolomAda(c, "pemesanan", "id_pengguna")
                    || tabelAda(c, "pengguna")) {
                try (Statement s = c.createStatement()) {
                    s.executeUpdate("DROP TABLE IF EXISTS pembayaran");
                    s.executeUpdate("DROP TABLE IF EXISTS pemesanan");
                    s.executeUpdate("DROP TABLE IF EXISTS fasilitas_tambahan");
                    s.executeUpdate("DROP TABLE IF EXISTS fasilitas");
                    s.executeUpdate("DROP TABLE IF EXISTS pengguna");
                }
            }
            // Skema lama fasilitas_tambahan memakai primary key gabungan
            // (id_fasilitas, nama_fasilitas). Migrasikan ke id_fasilitas_tambahan
            // agar sesuai ERD; isi katalog tambahan akan disemai ulang.
            if (tabelAda(c, "fasilitas_tambahan")
                    && !kolomAda(c, "fasilitas_tambahan", "id_fasilitas_tambahan")) {
                try (Statement s = c.createStatement()) {
                    s.executeUpdate("DROP TABLE IF EXISTS fasilitas_tambahan");
                }
            }
            try (Statement s = c.createStatement()) {
                s.execute("PRAGMA journal_mode = WAL");
                s.executeUpdate("CREATE TABLE IF NOT EXISTS fasilitas ("
                        + "id_fasilitas TEXT PRIMARY KEY, "
                        + "nama TEXT NOT NULL, "
                        + "kategori TEXT NOT NULL "
                        + "CHECK (kategori IN ('INDOOR','OUTDOOR')), "
                        + "jam_buka INTEGER NOT NULL, "
                        + "jam_tutup INTEGER NOT NULL, "
                        + "tarif_per_jam INTEGER NOT NULL, "
                        + "ikon TEXT, "
                        + "deskripsi TEXT)");
                s.executeUpdate("CREATE TABLE IF NOT EXISTS fasilitas_tambahan ("
                        + "id_fasilitas_tambahan INTEGER PRIMARY KEY AUTOINCREMENT, "
                        + "id_fasilitas TEXT NOT NULL "
                        + "REFERENCES fasilitas(id_fasilitas) ON DELETE CASCADE, "
                        + "nama_fasilitas TEXT NOT NULL)");
                s.executeUpdate("CREATE TABLE IF NOT EXISTS pemesanan ("
                        + "kode_pemesanan TEXT PRIMARY KEY, "
                        + "nama_pelanggan TEXT NOT NULL, "
                        + "id_fasilitas TEXT NOT NULL "
                        + "REFERENCES fasilitas(id_fasilitas), "
                        + "tanggal TEXT NOT NULL, "
                        + "jam_mulai INTEGER NOT NULL, "
                        + "durasi INTEGER NOT NULL CHECK (durasi >= 1), "
                        + "total INTEGER NOT NULL, "
                        + "status TEXT NOT NULL, "
                        + "dibuat TEXT NOT NULL)");
                s.executeUpdate("CREATE TABLE IF NOT EXISTS pembayaran ("
                        + "id_pembayaran INTEGER PRIMARY KEY AUTOINCREMENT, "
                        + "kode_pemesanan TEXT NOT NULL UNIQUE "
                        + "REFERENCES pemesanan(kode_pemesanan) ON DELETE CASCADE, "
                        + "metode TEXT NOT NULL, "
                        + "tujuan TEXT, "
                        + "jumlah INTEGER NOT NULL, "
                        + "waktu_bayar TEXT NOT NULL, "
                        + "status_bayar TEXT NOT NULL DEFAULT 'BERHASIL')");
                s.executeUpdate("CREATE INDEX IF NOT EXISTS idx_pemesanan_slot "
                        + "ON pemesanan (id_fasilitas, tanggal)");
                s.executeUpdate("CREATE INDEX IF NOT EXISTS idx_pemesanan_tanggal "
                        + "ON pemesanan (tanggal)");
            }
            siap = true;
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menyiapkan database: "
                    + e.getMessage(), e);
        }
    }

    private static boolean tabelAda(Connection c, String tabel)
            throws SQLException {
        String sql = "SELECT 1 FROM sqlite_master "
                + "WHERE type = 'table' AND name = ? LIMIT 1";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, tabel);
            try (ResultSet r = ps.executeQuery()) {
                return r.next();
            }
        }
    }

    private static boolean kolomAda(Connection c, String tabel, String kolom)
            throws SQLException {
        try (Statement s = c.createStatement();
             ResultSet r = s.executeQuery("PRAGMA table_info(" + tabel + ")")) {
            while (r.next()) {
                if (kolom.equalsIgnoreCase(r.getString("name"))) {
                    return true;
                }
            }
        }
        return false;
    }

    private static Connection buka() throws SQLException {
        Connection c = DriverManager.getConnection(URL);
        try (Statement s = c.createStatement()) {
            s.execute("PRAGMA foreign_keys = ON");
            s.execute("PRAGMA busy_timeout = 5000");
        }
        return c;
    }

    // --------------------------------------------------------------- fasilitas

    /** Menyalin katalog arena dan fasilitas tambahannya bila belum ada. */
    public static void semaiFasilitas(List<Fasilitas> daftar) {
        try (Connection c = buka()) {
            boolean fasilitasKosong;
            boolean tambahanKosong;
            try (Statement s = c.createStatement()) {
                try (ResultSet r = s.executeQuery("SELECT COUNT(*) FROM fasilitas")) {
                    fasilitasKosong = r.next() && r.getInt(1) == 0;
                }
                try (ResultSet r = s.executeQuery(
                        "SELECT COUNT(*) FROM fasilitas_tambahan")) {
                    tambahanKosong = r.next() && r.getInt(1) == 0;
                }
            }
            if (!fasilitasKosong && !tambahanKosong) {
                return;
            }
            c.setAutoCommit(false);
            try {
                if (fasilitasKosong) {
                    String sql = "INSERT INTO fasilitas (id_fasilitas, nama, "
                            + "kategori, jam_buka, jam_tutup, tarif_per_jam, "
                            + "ikon, deskripsi) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
                    try (PreparedStatement ps = c.prepareStatement(sql)) {
                        for (Fasilitas f : daftar) {
                            ps.setString(1, f.getId());
                            ps.setString(2, f.getNama());
                            ps.setString(3, f.getKategori().name());
                            ps.setInt(4, f.getJamBuka());
                            ps.setInt(5, f.getJamTutup());
                            ps.setInt(6, f.getHargaPerJam());
                            ps.setString(7, f.getIkon());
                            ps.setString(8, f.getDeskripsi());
                            ps.executeUpdate();
                        }
                    }
                }
                if (tambahanKosong) {
                    String sqlTambahan = "INSERT INTO fasilitas_tambahan "
                            + "(id_fasilitas, nama_fasilitas) VALUES (?, ?)";
                    try (PreparedStatement ps = c.prepareStatement(sqlTambahan)) {
                        for (Fasilitas f : daftar) {
                            for (String tambahan : f.getFasilitasTambahan()) {
                                ps.setString(1, f.getId());
                                ps.setString(2, tambahan);
                                ps.executeUpdate();
                            }
                        }
                    }
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menyimpan fasilitas: "
                    + e.getMessage(), e);
        }
    }

    // --------------------------------------------------------------- pemesanan

    public static List<Pemesanan> muatPemesanan(Map<String, Fasilitas> peta) {
        String sql = "SELECT p.kode_pemesanan, p.nama_pelanggan, p.id_fasilitas, "
                + "p.tanggal, p.jam_mulai, p.durasi, p.total, p.status, b.metode "
                + "FROM pemesanan p "
                + "LEFT JOIN pembayaran b "
                + "ON b.kode_pemesanan = p.kode_pemesanan "
                + "ORDER BY p.dibuat DESC";
        List<Pemesanan> hasil = new ArrayList<>();
        try (Connection c = buka();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet r = ps.executeQuery()) {
            while (r.next()) {
                Fasilitas f = peta.get(r.getString("id_fasilitas"));
                if (f == null) {
                    continue;
                }
                String metode = r.getString("metode");
                Pembayaran pembayaran = JenisPembayaran
                        .dariKode(metode == null ? "QRIS" : metode).buat();
                hasil.add(new Pemesanan(
                        r.getString("kode_pemesanan"),
                        r.getString("nama_pelanggan"),
                        f,
                        LocalDate.parse(r.getString("tanggal")),
                        r.getInt("jam_mulai"),
                        r.getInt("durasi"),
                        r.getInt("total"),
                        pembayaran,
                        StatusPemesanan.dariKode(r.getString("status"))));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal membaca pemesanan: "
                    + e.getMessage(), e);
        }
        return hasil;
    }

    /** Semua pemesanan terkonfirmasi yang jadwalnya belum lewat, urut waktu. */
    public static List<Pemesanan> muatAntrean(Map<String, Fasilitas> peta) {
        LocalDate hariIni = LocalDate.now();
        List<Pemesanan> hasil = new ArrayList<>();
        for (Pemesanan p : muatPemesanan(peta)) {
            if (p.getStatus() == StatusPemesanan.TERKONFIRMASI
                    && !p.getTanggal().isBefore(hariIni)) {
                hasil.add(p);
            }
        }
        hasil.sort(Comparator.comparing(Pemesanan::getTanggal)
                .thenComparingInt(Pemesanan::getJamMulai)
                .thenComparing(Pemesanan::getKode));
        return hasil;
    }

    public static boolean adaBentrok(String idFasilitas, LocalDate tanggal,
                                     int jamMulai, int durasi) {
        String sql = "SELECT 1 FROM pemesanan "
                + "WHERE id_fasilitas = ? AND tanggal = ? "
                + "AND status IN ('MENUNGGU','TERKONFIRMASI') "
                + "AND jam_mulai < ? AND ? < jam_mulai + durasi LIMIT 1";
        try (Connection c = buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, idFasilitas);
            ps.setString(2, tanggal.toString());
            ps.setInt(3, jamMulai + durasi);
            ps.setInt(4, jamMulai);
            try (ResultSet r = ps.executeQuery()) {
                return r.next();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal mengecek jadwal: "
                    + e.getMessage(), e);
        }
    }

    public static List<Integer> jamTerisi(String idFasilitas, LocalDate tanggal) {
        String sql = "SELECT jam_mulai, durasi FROM pemesanan "
                + "WHERE id_fasilitas = ? AND tanggal = ? "
                + "AND status IN ('MENUNGGU','TERKONFIRMASI')";
        List<Integer> hasil = new ArrayList<>();
        try (Connection c = buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, idFasilitas);
            ps.setString(2, tanggal.toString());
            try (ResultSet r = ps.executeQuery()) {
                while (r.next()) {
                    int mulai = r.getInt("jam_mulai");
                    int durasi = r.getInt("durasi");
                    for (int jam = mulai; jam < mulai + durasi; jam++) {
                        if (!hasil.contains(jam)) {
                            hasil.add(jam);
                        }
                    }
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal membaca slot terisi: "
                    + e.getMessage(), e);
        }
        Collections.sort(hasil);
        return hasil;
    }

    /**
     * Menyimpan satu pemesanan beserta baris pembayarannya.
     * Kode dibuat dari tanggal + nomor urut pada hari itu.
     */
    public static Pemesanan simpanPemesanan(Fasilitas fasilitas,
                                            String namaPelanggan,
                                            LocalDate tanggal, int jamMulai,
                                            int durasi, Pembayaran pembayaran) {
        return simpan(fasilitas, namaPelanggan, tanggal, jamMulai, durasi,
                pembayaran, StatusPemesanan.TERKONFIRMASI, LocalDateTime.now());
    }

    static Pemesanan simpan(Fasilitas fasilitas, String namaPelanggan,
                            LocalDate tanggal, int jamMulai, int durasi,
                            Pembayaran pembayaran, StatusPemesanan status,
                            LocalDateTime dibuat) {
        int total = pembayaran.hitungTotal(fasilitas.hitungBiaya(durasi));
        SQLException terakhir = null;
        for (int percobaan = 0; percobaan < 3; percobaan++) {
            try (Connection c = buka()) {
                c.setAutoCommit(false);
                try {
                    String kode = kodeBerikutnya(c, tanggal);
                    String sql = "INSERT INTO pemesanan (kode_pemesanan, "
                            + "nama_pelanggan, id_fasilitas, tanggal, jam_mulai, "
                            + "durasi, total, status, dibuat) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
                    try (PreparedStatement ps = c.prepareStatement(sql)) {
                        ps.setString(1, kode);
                        ps.setString(2, namaPelanggan);
                        ps.setString(3, fasilitas.getId());
                        ps.setString(4, tanggal.toString());
                        ps.setInt(5, jamMulai);
                        ps.setInt(6, durasi);
                        ps.setInt(7, total);
                        ps.setString(8, status.name());
                        ps.setString(9, dibuat.toString());
                        ps.executeUpdate();
                    }
                    String sqlBayar = "INSERT INTO pembayaran "
                            + "(kode_pemesanan, metode, tujuan, jumlah, "
                            + "waktu_bayar, status_bayar) "
                            + "VALUES (?, ?, ?, ?, ?, 'BERHASIL')";
                    try (PreparedStatement ps = c.prepareStatement(sqlBayar)) {
                        ps.setString(1, kode);
                        ps.setString(2, pembayaran.getKode());
                        ps.setString(3, pembayaran.getTujuan());
                        ps.setInt(4, total);
                        ps.setString(5, dibuat.toString());
                        ps.executeUpdate();
                    }
                    c.commit();
                    return new Pemesanan(kode, namaPelanggan, fasilitas, tanggal,
                            jamMulai, durasi, total, pembayaran, status);
                } catch (SQLException e) {
                    c.rollback();
                    throw e;
                }
            } catch (SQLException e) {
                terakhir = e;
            }
        }
        throw new IllegalStateException("Gagal menyimpan pemesanan: "
                + (terakhir == null ? "tidak diketahui" : terakhir.getMessage()),
                terakhir);
    }

    private static String kodeBerikutnya(Connection c, LocalDate tanggal)
            throws SQLException {
        String awalan = String.format("SC-%02d%02d%02d-",
                tanggal.getYear() % 100, tanggal.getMonthValue(),
                tanggal.getDayOfMonth());
        String sql = "SELECT COALESCE(MAX(CAST(substr(kode_pemesanan, 11) "
                + "AS INTEGER)), 0) + 1 FROM pemesanan "
                + "WHERE kode_pemesanan LIKE ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, awalan + "%");
            try (ResultSet r = ps.executeQuery()) {
                int urut = r.next() ? r.getInt(1) : 1;
                return String.format("%s%03d", awalan, urut);
            }
        }
    }

    public static boolean ubahStatus(String kode, StatusPemesanan status) {
        String sql = "UPDATE pemesanan SET status = ? WHERE kode_pemesanan = ? "
                + "AND status IN ('MENUNGGU','TERKONFIRMASI')";
        try (Connection c = buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setString(2, kode);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal mengubah status: "
                    + e.getMessage(), e);
        }
    }

    /** @return {jumlah aktif, total jam, total biaya} */
    public static int[] statistik() {
        String sql = "SELECT "
                + "COALESCE(SUM(CASE WHEN status = 'TERKONFIRMASI' "
                + "THEN 1 ELSE 0 END), 0), "
                + "COALESCE(SUM(CASE WHEN status <> 'DIBATALKAN' "
                + "THEN durasi ELSE 0 END), 0), "
                + "COALESCE(SUM(CASE WHEN status <> 'DIBATALKAN' "
                + "THEN total ELSE 0 END), 0) FROM pemesanan";
        try (Connection c = buka();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery(sql)) {
            if (r.next()) {
                return new int[]{r.getInt(1), r.getInt(2), r.getInt(3)};
            }
            return new int[]{0, 0, 0};
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menghitung statistik: "
                    + e.getMessage(), e);
        }
    }

    // -------------------------------------------------------------------- seed

    /** Mengisi contoh pemesanan sekali saja, agar tabel tidak kosong. */
    public static void semaiContoh(List<Fasilitas> daftar) {
        try (Connection c = buka();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT COUNT(*) FROM pemesanan")) {
            if (r.next() && r.getInt(1) > 0) {
                return;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal memeriksa contoh data: "
                    + e.getMessage(), e);
        }
        LocalDate besok = LocalDate.now().plusDays(1);
        LocalDate lusa = LocalDate.now().plusDays(2);
        tambahContoh(daftar, "Budi Santoso", "badminton", besok, 9, 2,
                JenisPembayaran.QRIS, StatusPemesanan.TERKONFIRMASI);
        tambahContoh(daftar, "Siti Aminah", "futsal", besok, 16, 1,
                JenisPembayaran.TRANSFER, StatusPemesanan.TERKONFIRMASI);
        tambahContoh(daftar, "Rizky Pratama", "tenis-1", lusa, 19, 1,
                JenisPembayaran.QRIS, StatusPemesanan.TERKONFIRMASI);
    }

    private static void tambahContoh(List<Fasilitas> daftar, String namaPelanggan,
                                     String id, LocalDate tanggal, int jam,
                                     int durasi, JenisPembayaran jenis,
                                     StatusPemesanan status) {
        for (Fasilitas f : daftar) {
            if (f.getId().equals(id)) {
                simpan(f, namaPelanggan, tanggal, jam, durasi, jenis.buat(), status,
                        LocalDateTime.now());
                return;
            }
        }
    }
}
