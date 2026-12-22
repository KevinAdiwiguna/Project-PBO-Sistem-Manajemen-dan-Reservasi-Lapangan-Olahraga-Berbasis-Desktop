# Pembagian Tugas 4 Orang — Kevin, Zaky, Afi, Ningsih

Semua kode ada di satu folder `src/sportcenter/` (total 36 file Java). Setiap
anggota punya **bagian file sendiri** dan **tanggung jawab thread sendiri**,
lalu bekerja di **branch masing-masing**.

> Ganti `USERNAME/NAMA-REPO` pada semua perintah clone/push dengan akun dan
> nama repository GitHub kelompok.

## Tabel Ringkas

| No | Anggota | Branch | Bagian | File |
|---|---|---|---|---|
| 1 | **Kevin** | `fitur/kevin-model` | Model & OOP, thread `JamDigital`, ERD | 17 file `model/**`, `util/JamDigital.java`, `docs/ERD.*` |
| 2 | **Zaky** | `fitur/zaky-service` | Database, service, kerangka aplikasi, pemasangan jam di header, class diagram | `Main.java`, `db/BasisData.java`, `service/*`, `ui/AppFrame.java`, `ui/MainPanel.java`, `util/Format.java`, `docs/CLASS_DIAGRAM*` |
| 3 | **Afi** | `fitur/afi-pembayaran` | Antrean Beranda, katalog, riwayat, dialog pemesanan, thread `ProsesPembayaran`, use case | `util/ProsesPembayaran.java`, `ui/BerandaPanel.java`, `ui/DialogPemesanan.java`, `ui/FasilitasPanel.java`, `ui/KartuFasilitas.java`, `ui/RiwayatPanel.java`, `docs/USE_CASE.*` |
| 4 | **Ningsih** | `fitur/ningsih-dialog` | Dialog pembayaran & callback `PemantauPembayaran`, komponen UI, dokumentasi | `ui/DialogPembayaran.java`, `ui/Ui.java`, `ui/Theme.java`, `ui/Tombol.java`, `ui/KartuPanel.java`, `README.md`, `PEMBAGIAN_TUGAS.md` |

File dasar (`build.sh`, `run.sh`, `.gitignore`, `.vscode/settings.json`,
`lib/*.jar`) sudah disiapkan ketua di branch `main`.

## Pembagian Kerja Thread

| Anggota | Kelas / callback | Yang dikerjakan |
|---|---|---|
| **Kevin** | `util/JamDigital.java` | Loop thread daemon `run()` yang mengambil `LocalDateTime.now()` tiap detik dan mengirimnya lewat `SwingUtilities.invokeLater`; method `hentikan()` yang mematikan flag dan menginterrupt thread |
| **Zaky** | `util/JamDigital.PenerimaWaktu` dipakai di `ui/MainPanel.java` | Membuat objek `JamDigital`, memasang lambda `PenerimaWaktu` untuk mengubah label jam & tanggal di header, serta memanggil `jamDigital.hentikan()` saat aplikasi keluar |
| **Afi** | `util/ProsesPembayaran.java` | Tahapan simulasi pembayaran, method `kirim()` untuk laporan kemajuan, flag `dibatalkan`, dan penanganan `InterruptedException` supaya pembatalan selalu memanggil `laporBatal()` |
| **Ningsih** | `ui/DialogPembayaran.java` + `ProsesPembayaran.PemantauPembayaran` | Implementasi callback `kemajuan()`, `selesai()`, `dibatalkan()`; memperbarui `JProgressBar`/status di EDT; memanggil `service.pesan(...)` setelah selesai; menghubungkan tombol Batal ke `proses.batalkan()` |

---

## Persiapan Repo (dilakukan sekali oleh ketua / Kevin)

Jika repository belum ada di GitHub, buat repository kosong dulu (tanpa README)
dengan nama `NAMA-REPO`, lalu dari folder project:

```bash
cd project
git init
git branch -M main
git config user.name "Kevin"
git config user.email "email-kevin@contoh.com"
git add build.sh run.sh .gitignore .vscode/settings.json lib/ src/ docs/ README.md PEMBAGIAN_TUGAS.md
git commit -m "chore: versi awal project UNRAM Sport Center"
git remote add origin https://github.com/USERNAME/NAMA-REPO.git
git push -u origin main
```

Folder `out/` dan `data/` tidak ikut di-commit karena sudah ada di
`.gitignore`.

---

## 1. Kevin — Model & OOP + Thread `JamDigital`

Branch: `fitur/kevin-model`

File yang menjadi bagian Kevin:

```text
src/sportcenter/model/DapatDipesan.java
src/sportcenter/model/Pembayaran.java
src/sportcenter/model/Fasilitas.java
src/sportcenter/model/KategoriFasilitas.java
src/sportcenter/model/StatusPemesanan.java
src/sportcenter/model/JenisPembayaran.java
src/sportcenter/model/Pemesanan.java
src/sportcenter/model/fasilitas/Basket.java
src/sportcenter/model/fasilitas/BolaVoli.java
src/sportcenter/model/fasilitas/BuluTangkis.java
src/sportcenter/model/fasilitas/Futsal.java
src/sportcenter/model/fasilitas/Pickleball.java
src/sportcenter/model/fasilitas/SepakBola.java
src/sportcenter/model/fasilitas/Tenis.java
src/sportcenter/model/pembayaran/PembayaranQris.java
src/sportcenter/model/pembayaran/PembayaranTransfer.java
src/sportcenter/model/pembayaran/PembayaranTunai.java
src/sportcenter/util/JamDigital.java
docs/ERD.drawio
docs/ERD.png
```

Poin yang dijelaskan:

1. `Fasilitas` = **abstract class** dengan abstract method `getIkon()`.
2. `DapatDipesan` dan `Pembayaran` = **interface**.
3. 7 subclass mewarisi `Fasilitas`; `Tenis` dibuat 2 instance sehingga katalog
   berisi 8 arena (tanpa kolam renang).
4. `Pemesanan` menyimpan `namaPelanggan` (pengganti relasi ke `Pengguna`).
5. Field `private`/`final` + getter = **encapsulation**.
6. `JamDigital` = thread daemon; inner interface `PenerimaWaktu` (field
   `penerima`) adalah callback ke UI; `hentikan()` menghentikan loop.

Clone repo lalu push bagian Kevin:

```bash
git clone https://github.com/USERNAME/NAMA-REPO.git
cd NAMA-REPO
git config user.name "Kevin"
git config user.email "email-kevin@contoh.com"
git switch -c fitur/kevin-model
# kerjakan/rapikan file bagian Kevin, lalu:
git add src/sportcenter/model \
        src/sportcenter/util/JamDigital.java \
        docs/ERD.drawio docs/ERD.png
git commit -m "feat(model): model arena dan pembayaran, thread JamDigital, serta ERD"
git push -u origin fitur/kevin-model
```

---

## 2. Zaky — Database, Service, Kerangka Aplikasi & Jam Header

Branch: `fitur/zaky-service`

File yang menjadi bagian Zaky:

```text
src/sportcenter/Main.java
src/sportcenter/db/BasisData.java
src/sportcenter/service/SportCenterService.java
src/sportcenter/service/SlotTidakTersediaException.java
src/sportcenter/ui/AppFrame.java
src/sportcenter/ui/MainPanel.java
src/sportcenter/util/Format.java
docs/CLASS_DIAGRAM.drawio
docs/CLASS_DIAGRAM.png
```

Poin yang dijelaskan:

1. `BasisData` = lapisan **JDBC SQLite**: membuat tabel, seed 8 arena dan
   contoh pemesanan, `PreparedStatement`, transaksi `commit`/`rollback`, serta
   membangun ulang database lama yang masih memakai `pengguna`/`id_pengguna`.
2. Tabel `pemesanan` menyimpan `nama_pelanggan`; query `muatAntrean()` mengambil
   pemesanan `TERKONFIRMASI` yang belum lewat, urut tanggal dan jam.
3. `SportCenterService` = **singleton** (`getInstance()`) dan pusat validasi
   slot; melempar `SlotTidakTersediaException` bila bentrok.
4. `AppFrame` langsung membuka `MainPanel` (tanpa login) dan memanggil
   `mainPanel.hentikan()` saat keluar.
5. `MainPanel` memasang `JamDigital` ke header: lambda `PenerimaWaktu`
   memperbarui label jam & tanggal; `hentikan()` mematikan thread jam.
6. `Format` = helper rupiah, tanggal, dan jam.

Clone repo lalu push bagian Zaky:

```bash
git clone https://github.com/USERNAME/NAMA-REPO.git
cd NAMA-REPO
git config user.name "Zaky"
git config user.email "email-zaky@contoh.com"
git switch -c fitur/zaky-service
# kerjakan/rapikan file bagian Zaky, lalu:
git add src/sportcenter/Main.java \
        src/sportcenter/db/BasisData.java \
        src/sportcenter/service \
        src/sportcenter/ui/AppFrame.java \
        src/sportcenter/ui/MainPanel.java \
        src/sportcenter/util/Format.java \
        docs/CLASS_DIAGRAM.drawio docs/CLASS_DIAGRAM.png
git commit -m "feat(service): database SQLite, service, kerangka aplikasi, dan jam di header"
git push -u origin fitur/zaky-service
```

---

## 3. Afi — Antrean, Katalog, Riwayat, Dialog Pemesanan & Thread Pembayaran

Branch: `fitur/afi-pembayaran`

File yang menjadi bagian Afi:

```text
src/sportcenter/util/ProsesPembayaran.java
src/sportcenter/ui/BerandaPanel.java
src/sportcenter/ui/DialogPemesanan.java
src/sportcenter/ui/FasilitasPanel.java
src/sportcenter/ui/KartuFasilitas.java
src/sportcenter/ui/RiwayatPanel.java
docs/USE_CASE.drawio
docs/USE_CASE.png
```

Poin yang dijelaskan:

1. `BerandaPanel` tidak lagi memakai bagian judul atas; isinya ringkasan,
   **tabel antrean semua pemesanan** (`JTable` dari `getDaftarAntrean()`), dan
   arena unggulan. Kolom tabel: Pelanggan, Arena, Tanggal, Jam, Kode.
2. `DialogPemesanan` menambah kolom **NAMA PELANGGAN** (validasi tidak boleh
   kosong) dan meneruskannya ke `DialogPembayaran`.
3. `FasilitasPanel` + `KartuFasilitas` menampilkan katalog 8 arena dengan grid
   dinamis; `RiwayatPanel` menampilkan kolom Pelanggan, detail, dan tombol
   Batalkan.
4. `ProsesPembayaran` = thread simulasi 0–100% dengan `PemantauPembayaran`
   (`kemajuan`, `selesai`, `dibatalkan`), flag `dibatalkan`, dan `batalkan()`.
   Setelah dibatalkan, callback kemajuan/keberhasilan yang terlambat diabaikan;
   `InterruptedException` selalu dilaporkan sebagai pembatalan.

Clone repo lalu push bagian Afi:

```bash
git clone https://github.com/USERNAME/NAMA-REPO.git
cd NAMA-REPO
git config user.name "Afi"
git config user.email "email-afi@contoh.com"
git switch -c fitur/afi-pembayaran
# kerjakan/rapikan file bagian Afi, lalu:
git add src/sportcenter/util/ProsesPembayaran.java \
        src/sportcenter/ui/BerandaPanel.java \
        src/sportcenter/ui/DialogPemesanan.java \
        src/sportcenter/ui/FasilitasPanel.java \
        src/sportcenter/ui/KartuFasilitas.java \
        src/sportcenter/ui/RiwayatPanel.java \
        docs/USE_CASE.drawio docs/USE_CASE.png
git commit -m "feat(ui): antrean beranda, input nama pelanggan, riwayat, dan thread pembayaran"
git push -u origin fitur/afi-pembayaran
```

---

## 4. Ningsih — Dialog Pembayaran, Komponen UI & Dokumentasi

Branch: `fitur/ningsih-dialog`

File yang menjadi bagian Ningsih:

```text
src/sportcenter/ui/DialogPembayaran.java
src/sportcenter/ui/Ui.java
src/sportcenter/ui/Theme.java
src/sportcenter/ui/Tombol.java
src/sportcenter/ui/KartuPanel.java
README.md
PEMBAGIAN_TUGAS.md
```

Poin yang dijelaskan:

1. `DialogPembayaran` menampilkan nama pelanggan dan ringkasan; saat **BAYAR
   SEKARANG** ditekan, `ProsesPembayaran` dijalankan dengan implementasi
   `ProsesPembayaran.PemantauPembayaran`.
2. `kemajuan()` memperbarui `JProgressBar` dan status; `selesai()` memanggil
   `service.pesan(fasilitas, namaPelanggan, ...)` lalu menampilkan kode booking;
   `dibatalkan()` mengembalikan tombol Bayar. Semua callback sudah dikirim
   thread lewat `SwingUtilities.invokeLater`, jadi aman di EDT.
3. Tombol **Batal** saat proses berjalan memanggil `proses.batalkan()`; jika
   belum berjalan, dialog langsung ditutup.
4. `Theme`, `Tombol`, `KartuPanel`, dan `Ui` = komponen/helper UI; helper dan
   warna yang tidak terpakai sudah dihapus.
5. `README.md` dan dokumen ini menjelaskan revisi, struktur, cara menjalankan,
   pembagian tugas, dan alasan penggunaan `BorderLayout`.

Clone repo lalu push bagian Ningsih:

```bash
git clone https://github.com/USERNAME/NAMA-REPO.git
cd NAMA-REPO
git config user.name "Ningsih"
git config user.email "email-ningsih@contoh.com"
git switch -c fitur/ningsih-dialog
# kerjakan/rapikan file bagian Ningsih, lalu:
git add src/sportcenter/ui/DialogPembayaran.java \
        src/sportcenter/ui/Ui.java \
        src/sportcenter/ui/Theme.java \
        src/sportcenter/ui/Tombol.java \
        src/sportcenter/ui/KartuPanel.java \
        README.md PEMBAGIAN_TUGAS.md
git commit -m "feat(ui): dialog pembayaran dengan PemantauPembayaran dan dokumentasi"
git push -u origin fitur/ningsih-dialog
```

---

## Setelah Semua Branch Di-push

1. Buka Pull Request dari masing-masing branch ke `main` di GitHub (atau minta
   ketua me-merge). Karena file setiap orang berbeda, merge tidak saling
   menimpa.
2. Setelah keempatnya masuk ke `main`, jalankan verifikasi dari clone bersih:

```bash
git clone https://github.com/USERNAME/NAMA-REPO.git
cd NAMA-REPO
./build.sh
./run.sh
```

3. Cek aplikasi: Beranda menampilkan antrean (3 contoh pemesanan aktif),
   katalog 8 arena, pemesanan baru dengan nama pelanggan, simulasi pembayaran
   + tombol Batal, dan riwayat.

## Contoh Pesan Commit

| Anggota | Contoh pesan commit |
|---|---|
| Kevin | `feat(model): model arena dan pembayaran, thread JamDigital, serta ERD` |
| Zaky | `feat(service): database SQLite, service, kerangka aplikasi, dan jam di header` |
| Afi | `feat(ui): antrean beranda, input nama pelanggan, riwayat, dan thread pembayaran` |
| Ningsih | `feat(ui): dialog pembayaran dengan PemantauPembayaran dan dokumentasi` |

## Checklist

- [ ] Nama dan NIM setiap anggota sudah diisi di laporan/README.
- [ ] Repository `main` sudah berisi file dasar dan semua source.
- [ ] Kevin: branch `fitur/kevin-model` berisi model, `JamDigital`, dan ERD
      yang sudah di-push.
- [ ] Zaky: branch `fitur/zaky-service` berisi database, service, kerangka
      aplikasi, `MainPanel` dengan jam header, dan class diagram.
- [ ] Afi: branch `fitur/afi-pembayaran` berisi antrean Beranda, dialog
      pemesanan dengan nama pelanggan, katalog, riwayat, `ProsesPembayaran`,
      dan use case.
- [ ] Ningsih: branch `fitur/ningsih-dialog` berisi `DialogPembayaran`, helper
      UI, `README.md`, dan `PEMBAGIAN_TUGAS.md`.
- [ ] Keempat PR sudah di-merge ke `main`.
- [ ] `./build.sh` berhasil di `main` dan `./run.sh` membuka aplikasi tanpa
      login.
- [ ] Pemesanan baru meminta nama pelanggan dan muncul di antrean Beranda.
- [ ] Tombol Batal di dialog pembayaran menghentikan proses dan mengaktifkan
      kembali tombol Bayar.
- [ ] Riwayat tetap ada setelah aplikasi ditutup lalu dibuka lagi.
- [ ] `docs/ERD.png`, `docs/USE_CASE.png`, `docs/CLASS_DIAGRAM.png`, dan
      `docs/CLASS_DIAGRAM.drawio` ikut ter-commit.
