package sportcenter.model.pembayaran;

import java.awt.Color;

import sportcenter.model.Pembayaran;

/** Pembayaran tunai di loket Sport Center. */
public class PembayaranTunai implements Pembayaran {

    @Override
    public String getKode() {
        return "TUNAI";
    }

    @Override
    public String getNama() {
        return "Tunai di Loket";
    }

    @Override
    public String getDeskripsi() {
        return "Bayar langsung di loket sebelum jadwal bermain dimulai.";
    }

    @Override
    public String getInstruksi() {
        return "1. Datang ke loket Sport Center UNRAM minimal 15 menit\n"
                + "   sebelum jadwal bermain.\n"
                + "2. Tunjukkan kode booking kepada petugas.\n"
                + "3. Bayar tunai sesuai total tagihan.\n"
                + "4. Slot tetap terkunci setelah pembayaran dikonfirmasi.";
    }

    @Override
    public int hitungTotal(int subtotal) {
        return subtotal;
    }

    @Override
    public Color getWarna() {
        return new Color(0xB45309);
    }

    @Override
    public String getTujuan() {
        return "LOKET SPORT CENTER • LANTAI 1";
    }
}
