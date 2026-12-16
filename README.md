# UNRAM Sport Center — Project PBO

Aplikasi desktop Java untuk memesan lapangan **Sport Center Universitas Mataram**.
Project ini sengaja dibuat sederhana: **satu akun pengguna**, **sembilan fasilitas**,
dan **tarif yang sama** untuk semua arena (Rp 10.000/jam).

## Fitur

- Login satu akun mahasiswa.
- Melihat katalog 9 fasilitas: bulu tangkis, basket, voli, futsal, pickleball,
  sepak bola, tenis 1, tenis 2, dan kolam renang.
- Memilih tanggal, jam mulai, durasi, dan metode pembayaran.
- Slot yang sudah dipesan otomatis tidak muncul di pilihan jam.
- Simulasi pembayaran dengan progress bar dan kode booking.
- E-tiket ringkas berisi kode booking, jadwal, total, dan status.
- Riwayat pemesanan dalam tabel, bisa melihat detail dan membatalkan pesanan.
- Jam digital di header diperbarui oleh thread.
- Data pengguna, fasilitas, pemesanan, dan pembayaran disimpan di **SQLite**,
  jadi riwayat tetap ada setelah aplikasi ditutup.

## Pembagian Tugas Kelompok

Struktur folder tetap satu (`src/sportcenter/`). Yang dibagi adalah **urutan
push per node**, sehingga riwayat commit menunjukkan kontribusi tiap orang:

| Node | Anggota | Bagian | File |
|---|---|---|---|
| 0 | Ketua | Inisialisasi repo | `build.sh`, `run.sh`, `.gitignore`, `.vscode/`, `lib/` |
| 1 | Anggota 1 | Model & OOP | `src/sportcenter/model/` |
| 2 | Anggota 2 | Transaksi, service, database, thread | `model/Pemesanan.java`, `model/JenisPembayaran.java`, `model/pembayaran/`, `db/`, `service/`, `util/` |
| 3 | Anggota 3 | Komponen UI & dialog | `ui/Theme`, `Ui`, `Tombol`, `KartuPanel`, `Dialog*` |
| 4 | Anggota 4 | Kerangka UI & halaman | `Main.java`, `AppFrame`, `Login`, `MainPanel`, panel halaman |

Daftar file lengkap per node, urutan merge, dan contoh commit ada di
[`PEMBAGIAN_TUGAS.md`](PEMBAGIAN_TUGAS.md).

## Akun Demo

| Field | Nilai |
|---|---|
| Username | `admin` |
| Kata sandi | `admin` |

## Cara Menjalankan

Prasyarat: **JDK 11 atau lebih baru**. Driver SQLite sudah disertakan di
folder `lib/`, jadi tidak perlu mengunduh apa pun.

```bash
cd project
chmod +x run.sh build.sh
./run.sh
```

`run.sh` otomatis meng-compile `src/` ke `out/`, lalu menjalankan aplikasi
dengan classpath `out:lib/*`.

Kalau ingin build saja:

```bash
./build.sh
```

Atau manual (harus dijalankan dari folder project, karena `data/` dan `lib/`
memakai path relatif):

```bash
mkdir -p out
find src -name "*.java" -print0 | xargs -0 javac -encoding UTF-8 -d out
java -Dawt.useSystemAAFontSettings=on -Dswing.aatext=true \
     -cp "out:lib/*" sportcenter.Main
```

Jika memakai VS Code, source path dan library sudah diatur di
`.vscode/settings.json`.

## Database SQLite

Data aplikasi disimpan di **`data/sportcenter.db`** (format SQLite). File dan
tabelnya dibuat otomatis saat aplikasi pertama kali dijalankan, lengkap dengan
seed 1 pengguna, 9 fasilitas, dan 4 contoh pemesanan.

- Semua SQL ada di satu tempat: `src/sportcenter/db/BasisData.java`.
- `SportCenterService` memanggil `BasisData`, sedangkan UI tidak pernah
  menulis SQL langsung.
- Koneksi memakai `PRAGMA foreign_keys = ON`, mode WAL, dan `busy_timeout`
  5 detik supaya dua instance aplikasi bisa jalan bersamaan.
- Menyimpan pemesanan dan pembayarannya dilakukan dalam satu transaksi.

Memeriksa isi database dari terminal:

```bash
sqlite3 data/sportcenter.db ".tables"
sqlite3 -header -column data/sportcenter.db \
  "select kode_pemesanan, id_fasilitas, tanggal, jam_mulai, durasi, total, status from pemesanan;"
```

Mengembalikan data ke kondisi awal: hapus foldernya, lalu jalankan aplikasi
lagi.

```bash
rm -rf data
./run.sh
```

Entity Relationship Diagram (ERD) tersedia di
[`docs/ERD.png`](docs/ERD.png) dan bisa diedit lewat
[`docs/ERD.drawio`](docs/ERD.drawio) di [draw.io](https://app.diagrams.net/).

## Struktur Project

```text
project/
├── build.sh
├── run.sh
├── node-push.sh
├── README.md
├── PEMBAGIAN_TUGAS.md
├── lib/                             (driver JDBC SQLite + slf4j)
│   ├── sqlite-jdbc-3.46.1.3.jar
│   ├── slf4j-api-2.0.16.jar
│   └── slf4j-nop-2.0.16.jar
├── docs/
│   ├── ERD.png                      (gambar ERD)
│   └── ERD.drawio                   (sumber ERD)
├── data/
│   └── sportcenter.db               (dibuat otomatis, tidak di-commit)
└── src/sportcenter/
    ├── Main.java
    ├── model/
    │   ├── DapatDipesan.java        (interface)
    │   ├── Pembayaran.java          (interface)
    │   ├── Fasilitas.java           (abstract class)
    │   ├── fasilitas/               (8 subclass arena)
    │   ├── pembayaran/              (QRIS, transfer, tunai)
    │   ├── Pemesanan.java
    │   ├── Pengguna.java
    │   ├── JenisPembayaran.java
    │   ├── KategoriFasilitas.java
    │   └── StatusPemesanan.java
    ├── db/
    │   └── BasisData.java           (skema, seed, CRUD, transaksi SQLite)
    ├── service/
    │   ├── SportCenterService.java
    │   └── SlotTidakTersediaException.java
    ├── ui/
    │   ├── AppFrame.java
    │   ├── LoginPanel.java
    │   ├── MainPanel.java
    │   ├── BerandaPanel.java
    │   ├── FasilitasPanel.java
    │   ├── RiwayatPanel.java
    │   ├── KartuFasilitas.java
    │   ├── DialogPemesanan.java
    │   ├── DialogPembayaran.java
    │   ├── KartuPanel.java
    │   ├── Tombol.java
    │   ├── Theme.java
    │   └── Ui.java
    └── util/
        ├── Format.java
        ├── JamDigital.java
        └── ProsesPembayaran.java
```

## Penerapan Materi PBO

| Materi | Lokasi | Penjelasan singkat |
|---|---|---|
| **Abstract class** | `Fasilitas.java` | Menyimpan data umum arena dan memiliki abstract method `getIkon()`. |
| **Inheritance** | `model/fasilitas/*` | `BuluTangkis`, `Futsal`, `Basket`, dan lainnya mewarisi `Fasilitas`. |
| **Interface** | `DapatDipesan.java` | Kontrak `tersedia(...)` dan `getHargaPerJam()` untuk semua arena. |
| **Interface + polymorphism** | `Pembayaran.java` + `model/pembayaran/*` | QRIS, transfer, dan tunai punya instruksi serta perilaku sendiri. |
| **Polymorphism** | `MainPanel`, `KartuFasilitas` | Semua arena diperlakukan sebagai `Fasilitas`, lalu method `getIkon()` dan `getWarna()` dipanggil. |
| **Encapsulation** | Semua class model | Field `private`, diakses lewat getter. |
| **Thread** | `JamDigital.java` | Thread daemon memperbarui jam di header setiap detik. |
| **Thread + Swing** | `ProsesPembayaran.java` | Proses pembayaran berjalan di thread lain, lalu memperbarui progress bar lewat `SwingUtilities.invokeLater`. |
| **Swing** | `ui/*` | `JFrame`, `JPanel`, `JButton`, `JComboBox`, `JTable`, `JDialog`, `JOptionPane`. |
| **AWT** | `Theme.java`, `Tombol.java`, `KartuPanel.java` | Memakai `Color`, `Font`, `Dimension`, dan `Graphics2D` untuk komponen kustom sederhana. |
| **Exception** | `SlotTidakTersediaException.java` | Dilempar saat slot sudah dipesan atau di luar jam operasional. |
| **JDBC / database** | `db/BasisData.java` | `Connection`, `PreparedStatement`, `ResultSet`, transaksi `commit`/`rollback` ke SQLite. |
| **Collection** | `SportCenterService.java`, `BasisData.java` | `ArrayList` untuk katalog fasilitas dan hasil query; `Map` untuk mencari fasilitas berdasarkan id. |

## Hubungan Class Utama

```text
              <<interface>>              <<interface>>
             DapatDipesan               Pembayaran
                  ▲                          ▲
                  │                          │
          Fasilitas (abstract)        PembayaranQris
          /     |     |     \          PembayaranTransfer
   BuluTangkis Basket Futsal ...       PembayaranTunai
                  │
                  ▼
              Pemesanan ──────────► Pengguna
                  ▲
                  │
          SportCenterService (singleton)
                  │
                  ▼
          BasisData  ──────────►  data/sportcenter.db (SQLite)
```

`Pemesanan` menyimpan satu `Fasilitas`, satu `Pembayaran`, tanggal, jam,
durasi, total, dan status. `SportCenterService` menjadi satu tempat untuk
mengecek bentrok jadwal dan mengatur transaksi, sedangkan `BasisData` yang
menjalankan SQL ke file SQLite.

## Alur Pemesanan

1. Login memakai akun demo.
2. Buka menu **Fasilitas**, lalu klik **Pesan** pada arena.
3. Pilih tanggal, jam mulai, durasi, dan metode pembayaran.
4. Klik **Pesan & Bayar**, lalu **Bayar Sekarang** pada dialog pembayaran.
5. Setelah progress selesai, kode booking muncul dan e-tiket ditampilkan.
6. Cek atau batalkan pesanan di menu **Riwayat**.

## Catatan

- Pembayaran hanya **simulasi** untuk kebutuhan pembelajaran; tidak ada uang
  yang benar-benar dipindahkan.
- Riwayat pemesanan tersimpan permanen di `data/sportcenter.db`. Folder
  `data/` tidak ikut di-commit (lihat `.gitignore`); hapus foldernya untuk
  mengulang dari data contoh.
- Kata sandi disimpan apa adanya di tabel `pengguna` karena ini aplikasi demo.
  Untuk produksi, gunakan hashing (misalnya BCrypt).
- Tarif semua arena sengaja dibuat sama: **Rp 10.000/jam**.
- Jumlah pengguna sengaja dibuat satu sesuai permintaan project.
- Katalog 9 arena tetap dibuat sebagai subclass Java, lalu disalin sekali ke
  tabel `fasilitas`. Tujuannya agar materi inheritance dan database sama-sama
  terlihat.
- Untuk mengganti nama/NIM pemilik akun, ubah objek `Pengguna` di
  `SportCenterService` lalu hapus `data/` agar seed dijalankan ulang.
