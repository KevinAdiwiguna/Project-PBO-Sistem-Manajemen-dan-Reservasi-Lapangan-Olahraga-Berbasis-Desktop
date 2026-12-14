package sportcenter.model.pembayaran;

import java.awt.Color;

import sportcenter.model.Pembayaran;

/** Pembayaran melalui virtual account bank. */
public class PembayaranTransfer implements Pembayaran {

    private static final String VIRTUAL_ACCOUNT = "8808 0812 3456 7890";

    @Override
    public String getKode() {
        return "TRANSFER";
    }

    @Override
    public String getNama() {
        return "Transfer Bank";
    }

    @Override
    public String getDeskripsi() {
        return "Transfer ke virtual account resmi Sport Center UNRAM.";
    }

    @Override
    public String getInstruksi() {
        return "1. Buka m-banking dan pilih Transfer ke Virtual Account.\n"
                + "2. Masukkan nomor VA di samping.\n"
                + "3. Nominal sudah sesuai total pembayaran.\n"
                + "4. Kode booking terbit otomatis setelah dana diterima.";
    }

    @Override
    public int hitungTotal(int subtotal) {
        return subtotal;
    }

    @Override
    public Color getWarna() {
        return new Color(0x0F766E);
    }

    @Override
    public String getTujuan() {
        return VIRTUAL_ACCOUNT;
    }
}
