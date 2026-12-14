package sportcenter.model.pembayaran;

import java.awt.Color;

import sportcenter.model.Pembayaran;

/** Pembayaran QRIS: total sama, konfirmasi otomatis lewat simulasi. */
public class PembayaranQris implements Pembayaran {

    @Override
    public String getKode() {
        return "QRIS";
    }

    @Override
    public String getNama() {
        return "QRIS / E-Wallet";
    }

    @Override
    public String getDeskripsi() {
        return "Scan kode QRIS dengan aplikasi bank atau e-wallet kamu.";
    }

    @Override
    public String getInstruksi() {
        return "1. Buka aplikasi mobile banking atau e-wallet.\n"
                + "2. Pilih menu pembayaran QRIS.\n"
                + "3. Selesaikan pembayaran sesuai total tagihan.\n"
                + "4. Kode booking terbit otomatis setelah pembayaran.";
    }

    @Override
    public int hitungTotal(int subtotal) {
        return subtotal;
    }

    @Override
    public Color getWarna() {
        return new Color(0x005EC9);
    }

    @Override
    public String getTujuan() {
        return "UNRAM SPORT CENTER • QRIS";
    }
}
