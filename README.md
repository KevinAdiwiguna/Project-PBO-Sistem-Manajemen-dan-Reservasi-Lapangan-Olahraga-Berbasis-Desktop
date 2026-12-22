# UNRAM Sport Center — Project PBO

Aplikasi desktop **Java Swing + SQLite** untuk petugas loket **Sport Center
Universitas Mataram**. Aplikasi langsung terbuka ke halaman Beranda tanpa
login: petugas mencatat nama pelanggan, memilih arena dan jadwal, lalu
menjalankan simulasi pembayaran. Katalog berisi **8 arena** dengan tarif
seragam **Rp 10.000/jam**.

## Fitur

- **Antrean pemesanan** di Beranda: semua pemesanan aktif (status
  `TERKONFIRMASI` dan tanggal belum lewat), diurutkan berdasarkan tanggal dan
  jam. Kolom: Pelanggan, Arena, Tanggal, Jam, dan Kode.
- **Katalog 8 arena**: bulu tangkis, basket, bola voli, futsal, pickleball,
  sepak bola, tenis 1, dan tenis 2. Tidak ada kolam renang.
- **Nama pelanggan** diisi saat memesan dan disimpan di
  `pemesanan.nama_pelanggan`; namanya tampil di antrean, riwayat, dan detail.
- **Form pemesanan**: nama pelanggan, tanggal (7 hari ke depan), jam mulai,
  durasi 1–4 jam, dan metode pembayaran (QRIS, transfer bank, tunai).
- **Validasi slot**: jam yang sudah terisi atau bentrok tidak bisa dipilih.
- **Simulasi pembayaran** dengan progress bar di thread terpisah, kode
  booking, dan pembatalan di tengah proses.
- **Riwayat pemesanan** semua pelanggan: lihat detail dan batalkan pesanan.
- **Jam digital** di header yang diperbarui oleh thread `JamDigital`.
- **Penyimpanan SQLite** di `data/sportcenter.db` (fasilitas, fasilitas
  tambahan, pemesanan, pembayaran), sehingga data tetap ada setelah aplikasi
  ditutup.

## Revisi dari Dosen

| No | Revisi | Wujud di project |
|---|---|---|
| 1 | Perbaiki bagian atas GUI Beranda | Bagian judul atas Beranda dihapus; halaman langsung menampilkan ringkasan, antrean, dan arena |
| 2 | Antrean semua pemesanan | `BerandaPanel` menampilkan `JTable` dari `SportCenterService.getDaftarAntrean()` |
| 3 | Kode UI sederhana dan singkat | Panel disusun dengan `BorderLayout`/`BoxLayout`/`GridLayout` dan helper kecil di `Ui` |
| 4 | Perjelas nama `pendengar()`/`Pendengar` | Menjadi `JamDigital.PenerimaWaktu` (`penerima`) dan `ProsesPembayaran.PemantauPembayaran` (`pemantau`) |
| 5 | Perbaiki label/wording GUI | Navigasi: Beranda, Arena, Riwayat; header: PETUGAS LOKET / KASIR / ADMIN; detail: detail pemesanan (bukan e-tiket) |
| 6 | Hapus login username/nama | `LoginPanel` dan model `Pengguna` dihapus; `MainPanel` dibuka langsung oleh `AppFrame` |
| 7 | Bagi pekerjaan thread ke empat orang | Lihat tabel pembagian di bawah dan `PEMBAGIAN_TUGAS.md` |
| 8 | Input nama pelanggan saat memesan | Kolom `NAMA PELANGGAN` di `DialogPemesanan`; disimpan dan ditampilkan di antrean, riwayat, detail |
| 9 | Hapus Kolam Renang | `KolamRenang` dan kategori `AIR` dihapus; katalog menjadi 8 arena dari 7 subclass |
| 10 | Rapikan kode & dokumen | Method/konstanta UI yang tidak terpakai dihapus, `node-push.sh` dihapus, ERD/use case/class diagram diperbarui |

## Akun Demo

Tidak ada login. Aplikasi ini dipakai oleh **petugas loket (kasir/admin)**
sehingga langsung terbuka di halaman Beranda begitu dijalankan.

## Pembagian Tugas Kelompok

Semua kode tetap di satu folder `src/sportcenter/`. Yang dibagi adalah
**bagian/file** dan **tanggung jawab tiap thread**, lalu tiap anggota bekerja
di branch sendiri.

| No | Anggota | Bagian | File utama |
|---|---|---|---|
| 1 | **Kevin** | Model & OOP + thread `JamDigital` | seluruh `src/sportcenter/model/`, `util/JamDigital.java`, `docs/ERD.*` |
| 2 | **Zaky** | Database, service, kerangka aplikasi + pemasangan jam di header | `Main.java`, `db/BasisData.java`, `service/`, `ui/AppFrame.java`, `ui/MainPanel.java`, `util/Format.java`, `docs/CLASS_DIAGRAM*` |
| 3 | **Afi** | Antrean/katalog/riwayat, dialog pemesanan, thread `ProsesPembayaran` | `util/ProsesPembayaran.java`, `ui/BerandaPanel.java`, `ui/DialogPemesanan.java`, `ui/FasilitasPanel.java`, `ui/KartuFasilitas.java`, `ui/RiwayatPanel.java`, `docs/USE_CASE.*` |
| 4 | **Ningsih** | Dialog pembayaran, komponen UI, dokumentasi | `ui/DialogPembayaran.java`, `ui/Ui.java`, `ui/Theme.java`, `ui/Tombol.java`, `ui/KartuPanel.java`, `README.md`, `PEMBAGIAN_TUGAS.md` |

### Pembagian kerja thread

| Anggota | Thread | Tanggung jawab |
|---|---|---|
| Kevin | `JamDigital` | Menggerakkan loop thread (kirim waktu tiap detik lewat EDT) dan method `hentikan()` untuk menghentikan thread saat aplikasi ditutup |
| Zaky | `JamDigital.PenerimaWaktu` di `MainPanel` | Membuat `JamDigital`, memasang callback `PenerimaWaktu` yang memperbarui label jam & tanggal di header, dan memanggil `hentikan()` saat keluar |
| Afi | `ProsesPembayaran` | Tahapan simulasi pembayaran, laporan kemajuan, flag pembatalan, dan penanganan `InterruptedException` agar pembatalan selalu dilaporkan |
| Ningsih | `ProsesPembayaran.PemantauPembayaran` di `DialogPembayaran` | Menghubungkan callback ke `JProgressBar`/label status secara aman di EDT, menjalankan `service.pesan(...)` setelah selesai, dan menghubungkan tombol Batal ke `batalkan()` |

Perintah clone, membuat branch, staging file bagian masing-masing, commit, dan
push ada di [`PEMBAGIAN_TUGAS.md`](PEMBAGIAN_TUGAS.md).

## Cara Menjalankan

Prasyarat: **JDK 11 atau lebih baru**. Driver SQLite sudah disertakan di
folder `lib/`, jadi tidak perlu mengunduh apa pun.

```bash
cd project
chmod +x run.sh build.sh
./run.sh
```

`run.sh` otomatis meng-compile `src/` ke `out/`, lalu menjalankan aplikasi
dengan classpath `out:lib/*`. Jika hanya ingin build:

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
tabelnya dibuat otomatis saat aplikasi pertama kali dijalankan, lengkap
dengan seed 8 arena dan 3 contoh pemesanan:

- `fasilitas` — 8 arena, kategori hanya `INDOOR`/`OUTDOOR`.
- `fasilitas_tambahan` — `id_fasilitas_tambahan` (PK), `id_fasilitas` (FK ke
  `fasilitas`), `nama_fasilitas`.
- `pemesanan` — `kode_pemesanan`, `nama_pelanggan`, `id_fasilitas`, `tanggal`,
  `jam_mulai`, `durasi`, `total`, `status`, `dibuat`.
- `pembayaran` — `id_pembayaran`, `kode_pemesanan` (unik), `metode`, `tujuan`,
  `jumlah`, `waktu_bayar`, `status_bayar`.

Catatan penting:

- Semua SQL ada di satu tempat: `src/sportcenter/db/BasisData.java`.
- `SportCenterService` memanggil `BasisData`, sedangkan UI tidak pernah
  menulis SQL langsung.
- Koneksi memakai `PRAGMA foreign_keys = ON`, mode WAL, dan `busy_timeout`
  5 detik.
- Menyimpan pemesanan dan pembayarannya dilakukan dalam satu transaksi.
- Jika `data/sportcenter.db` lama (masih punya tabel `pengguna` atau kolom
  `id_pengguna`) ditemukan, `BasisData.siapkan()` otomatis menghapus dan
  membangun ulang tabel berisi data demo. Data lama berbasis akun tidak
  dimigrasikan karena skemanya sudah tidak dipakai.
- Tabel `fasilitas_tambahan` versi lama (PK gabungan) otomatis dibangun ulang
  dengan kolom `id_fasilitas_tambahan` lalu diisi ulang dari katalog, tanpa
  menghapus data pemesanan dan pembayaran.

Contoh query:

```bash
sqlite3 data/sportcenter.db ".tables"
sqlite3 -header -column data/sportcenter.db \
  "select kode_pemesanan, nama_pelanggan, id_fasilitas, tanggal, jam_mulai, durasi, total, status
   from pemesanan order by tanggal, jam_mulai;"
```

Mengembalikan data ke kondisi awal: hapus foldernya, lalu jalankan aplikasi
lagi.

```bash
rm -rf data
./run.sh
```

## Diagram

Semua diagram tersedia dalam PNG (untuk dibaca) dan `.drawio` (bisa diedit di
[draw.io](https://app.diagrams.net/)):

- **ERD** — [`docs/ERD.png`](docs/ERD.png) / [`docs/ERD.drawio`](docs/ERD.drawio).
  Menampilkan 4 tabel (`FASILITAS`, `FASILITAS_TAMBAHAN`, `PEMESANAN`,
  `PEMBAYARAN`) sesuai skema `data/sportcenter.db`. Primary key (PK) dan
  foreign key (FK) ditandai eksplisit pada atribut:
  `FASILITAS_TAMBAHAN.id_fasilitas_tambahan` (PK),
  `FASILITAS_TAMBAHAN.id_fasilitas` (FK), `PEMESANAN.id_fasilitas` (FK), dan
  `PEMBAYARAN.kode_pemesanan` (FK, UNIQUE), lengkap dengan relasi 1–N/1–1,
  nilai enum, dan catatan skema tanpa tabel pengguna.
- **Use Case Diagram** — [`docs/USE_CASE.png`](docs/USE_CASE.png) /
  [`docs/USE_CASE.drawio`](docs/USE_CASE.drawio). Aktor **Petugas Loket**,
  use case `Melakukan pemesanan` (`«extend»` dari Melihat katalog arena,
  `«include»` pembayaran), `Membatalkan pemesanan` (`«extend»` dari Melihat
  riwayat), serta `Mencetak bukti pembayaran` sebagai keluaran pembayaran.
- **Class Diagram** — [`docs/CLASS_DIAGRAM.png`](docs/CLASS_DIAGRAM.png) dan
  sumber satu halaman [`docs/CLASS_DIAGRAM.drawio`](docs/CLASS_DIAGRAM.drawio):
  kelas domain, layanan, database, util, dan lapisan UI disatukan dalam satu
  diagram beserta relasinya.

## Struktur Project

```text
project/
├── build.sh
├── run.sh
├── README.md
├── PEMBAGIAN_TUGAS.md
├── lib/                             (driver JDBC SQLite + slf4j)
│   ├── sqlite-jdbc-3.46.1.3.jar
│   ├── slf4j-api-2.0.16.jar
│   └── slf4j-nop-2.0.16.jar
├── docs/
│   ├── ERD.png / ERD.drawio
│   ├── CLASS_DIAGRAM.png
│   ├── CLASS_DIAGRAM.drawio         (satu halaman: domain, layanan, util, UI)
│   └── USE_CASE.png / USE_CASE.drawio
├── data/
│   └── sportcenter.db               (dibuat otomatis, tidak di-commit)
└── src/sportcenter/
    ├── Main.java
    ├── model/
    │   ├── DapatDipesan.java        (interface)
    │   ├── Pembayaran.java          (interface)
    │   ├── Fasilitas.java           (abstract class)
    │   ├── fasilitas/               (7 subclass arena)
    │   ├── pembayaran/              (QRIS, transfer, tunai)
    │   ├── Pemesanan.java
    │   ├── JenisPembayaran.java
    │   ├── KategoriFasilitas.java   (INDOOR, OUTDOOR)
    │   └── StatusPemesanan.java
    ├── db/
    │   └── BasisData.java           (skema, seed, CRUD, migrasi, transaksi SQLite)
    ├── service/
    │   ├── SportCenterService.java
    │   └── SlotTidakTersediaException.java
    ├── ui/
    │   ├── AppFrame.java
    │   ├── MainPanel.java           (header, navigasi, footer, pemasangan jam)
    │   ├── BerandaPanel.java        (ringkasan + tabel antrean)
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
        ├── JamDigital.java          (thread jam + PenerimaWaktu)
        └── ProsesPembayaran.java    (thread simulasi bayar + PemantauPembayaran)
```

## Penerapan Materi PBO

| Materi | Lokasi | Penjelasan singkat |
|---|---|---|
| **Abstract class** | `Fasilitas.java` | Menyimpan data umum arena dan memiliki abstract method `getIkon()`. |
| **Inheritance** | `model/fasilitas/*` | 7 subclass (`BuluTangkis`, `Basket`, `BolaVoli`, `Futsal`, `Pickleball`, `SepakBola`, `Tenis`) mewarisi `Fasilitas`; `Tenis` dipakai 2 kali sehingga total 8 arena. |
| **Interface** | `DapatDipesan.java` | Kontrak `tersedia(...)` dan `getHargaPerJam()` untuk semua arena. |
| **Interface + polymorphism** | `Pembayaran.java`, `model/pembayaran/*` | QRIS, transfer, dan tunai punya instruksi serta perilaku sendiri; UI memanggilnya lewat tipe `Pembayaran`. |
| **Polymorphism** | `MainPanel`, `KartuFasilitas`, `BerandaPanel` | Semua arena diperlakukan sebagai `Fasilitas`, lalu `getIkon()`, `getWarna()`, `getNama()` dipanggil. |
| **Encapsulation** | Semua class model | Field `private`/`final`, diakses lewat getter; `daftarFasilitas` dikembalikan sebagai list read-only. |
| **Inner interface (callback)** | `JamDigital.PenerimaWaktu`, `ProsesPembayaran.PemantauPembayaran` | Nama interface menjelaskan penerima laporan sehingga hubungan thread–UI jelas. |
| **Thread** | `JamDigital.java` | Thread daemon mengirim waktu tiap detik; `run()` berhenti saat `berjalan` false atau diinterrupt; `hentikan()` dipanggil dari `MainPanel`. |
| **Thread + Swing (EDT)** | `ProsesPembayaran.java` | Simulasi 0–100% berjalan di thread terpisah; pembaruan UI dikirim lewat `SwingUtilities.invokeLater`. Flag `dibatalkan` mencegah callback terlambat setelah Batal. |
| **Swing** | `ui/*` | `JFrame`, `JPanel`, `BorderLayout`, `CardLayout`, `JTable`, `JComboBox`, `JDialog`, `JProgressBar`, `JOptionPane`. |
| **AWT** | `Theme.java`, `Tombol.java`, `KartuPanel.java`, `AppFrame.java` | `Color`, `Font`, `Dimension`, `Graphics2D` untuk tombol, kartu, dan ikon jendela. |
| **Exception** | `SlotTidakTersediaException.java` | Dilempar saat slot bentrok, tanggal lewat, atau di luar jam operasional. |
| **JDBC / database** | `db/BasisData.java` | `Connection`, `PreparedStatement`, `ResultSet`, transaksi `commit`/`rollback` ke SQLite. |
| **Collection** | `SportCenterService.java`, `BasisData.java` | `ArrayList` untuk katalog dan hasil query; `Map` untuk mencari fasilitas berdasarkan id. |

## Kenapa Banyak `BorderLayout`?

`BorderLayout` membagi satu container menjadi **lima wilayah**:

```text
┌──────────────────────────────────────────┐
│                 NORTH                    │  tinggi mengikuti preferred size,
├───────────┬──────────────────┬───────────┤  lebar memenuhi container
│   WEST    │     CENTER       │   EAST    │
│ lebar     │ sisa ruang, bisa │ lebar     │
│ preferred │ membesar dua arah│ preferred │
├───────────┴──────────────────┴───────────┤
│                 SOUTH                    │
└──────────────────────────────────────────┘
```

- `NORTH` dan `SOUTH` dipakai untuk bagian yang punya tinggi tetap dan harus
  melebar penuh (header dan footer).
- `WEST` dan `EAST` dipakai untuk bagian bersebelahan secara horizontal dengan
  lebar tetap (logo, grup tombol, atau jam + tombol keluar).
- `CENTER` mengambil seluruh sisa ruang; hanya wilayah ini yang ikut membesar
  saat jendela di-resize.

Alasannya dipakai di banyak tempat:

1. **Struktur aplikasi memang berlapis.** `AppFrame` menaruh `MainPanel` di
   `CENTER`. `MainPanel` memakai `NORTH` untuk header, `CENTER` untuk isi
   halaman (`CardLayout`), dan `SOUTH` untuk footer. Di dalam header,
   `BorderLayout` lagi dipakai untuk merek (WEST), navigasi (CENTER), dan
   jam/petugas/tombol keluar (EAST). Footer juga WEST–CENTER–EAST.
2. **Halaman dan dialog mengikuti pola yang sama.** `BerandaPanel`,
   `DialogPemesanan`, dan `DialogPembayaran` memakai `NORTH` untuk judul/header,
   `CENTER` untuk isi, dan `SOUTH` untuk tombol. `KartuPanel`/`KartuFasilitas`
   memakai `NORTH` untuk header warna dan `CENTER` untuk detail.
3. **Sederhana dan tidak perlu posisi absolut.** Tidak ada `setBounds` manual;
   Swing mengatur ukuran mengikuti isi dan sisa ruang, sehingga UI tetap rapi
   saat jendela diperbesar.
4. **Kode singkat.** Satu container cukup beberapa baris `add(komponen, BorderLayout.X)`
   ditambah panel kecil (`FlowLayout`, `BoxLayout`, `GridLayout`, atau
   `GridBagLayout`) untuk bagian dalam. Kombinasi ini jauh lebih pendek
   dibanding menata semuanya dengan `GridBagLayout` atau `null` layout.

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
              Pemesanan ──────────► (berisi nama pelanggan, arena, jadwal,
                  ▲                   pembayaran, status)
                  │
          SportCenterService (singleton)
                  │
                  ▼
          BasisData  ──────────►  data/sportcenter.db (SQLite)
```

`Pemesanan` menyimpan kode booking, nama pelanggan, satu `Fasilitas`, satu
`Pembayaran`, tanggal, jam mulai, durasi, total, dan status.
`SportCenterService` menjadi satu tempat untuk mengecek bentrok jadwal,
mengambil antrean, dan mengatur transaksi, sedangkan `BasisData` yang
menjalankan SQL ke file SQLite.

## Alur Pemesanan

1. Jalankan aplikasi; Beranda langsung terbuka dan menampilkan antrean semua
   pemesanan aktif.
2. Buka menu **Arena**, lalu klik **Pesan** pada arena yang dipilih.
3. Isi **nama pelanggan**, pilih tanggal, jam mulai, durasi, dan metode
   pembayaran, lalu klik **LANJUT BAYAR**.
4. Di dialog pembayaran, klik **BAYAR SEKARANG**. Progress bar berjalan di
   thread `ProsesPembayaran`; tombol **Batal** menghentikan proses di tengah
   jalan.
5. Setelah selesai, kode booking terbit dan detail pemesanan ditampilkan.
   Pesanan baru langsung masuk antrean Beranda dan riwayat.
6. Pesanan bisa dilihat lagi atau dibatalkan di menu **Riwayat**.

## Catatan

- Pembayaran hanya **simulasi** untuk kebutuhan pembelajaran; tidak ada uang
  yang benar-benar dipindahkan.
- Riwayat pemesanan tersimpan permanen di `data/sportcenter.db`. Folder
  `data/` tidak ikut di-commit (lihat `.gitignore`); hapus foldernya untuk
  mengulang dari data contoh.
- Tarif semua arena sengaja dibuat sama: **Rp 10.000/jam**.
- Katalog 8 arena dibuat dari 7 subclass Java (`Tenis` dibuat 2 instance),
  lalu disalin ke tabel `fasilitas` agar materi inheritance dan database
  sama-sama terlihat.
- Tidak ada fitur akun/login karena aplikasi ditujukan untuk petugas loket.
