package sportcenter.util;

import javax.swing.SwingUtilities;

/**
 * Simulasi proses pembayaran di thread terpisah. UI tidak membeku karena
 * progress dikirim kembali ke Event Dispatch Thread lewat invokeLater.
 */
public class ProsesPembayaran extends Thread {

    /** Penerima laporan kemajuan, keberhasilan, atau pembatalan pembayaran. */
    public interface PemantauPembayaran {
        void kemajuan(int persen, String pesan);

        void selesai();

        void dibatalkan();
    }

    private final PemantauPembayaran pemantau;
    private volatile boolean dibatalkan;

    public ProsesPembayaran(PemantauPembayaran pemantau) {
        super("thread-pembayaran");
        this.pemantau = pemantau;
        setDaemon(true);
    }

    @Override
    public void run() {
        String[] tahap = {
                "Menghubungkan ke gateway pembayaran",
                "Memverifikasi transaksi",
                "Mengunci slot jadwal",
                "Menerbitkan kode booking"
        };
        int[] batas = {24, 58, 86, 100};

        try {
            int awal = 0;
            for (int i = 0; i < tahap.length; i++) {
                for (int persen = awal + 2; persen <= batas[i]; persen += 2) {
                    if (dibatalkan) {
                        laporBatal();
                        return;
                    }
                    kirim(persen, tahap[i]);
                    Thread.sleep(55);
                }
                awal = batas[i];
                Thread.sleep(160);
            }
            Thread.sleep(260);
            if (dibatalkan) {
                laporBatal();
                return;
            }
            kirim(100, "Pembayaran berhasil diverifikasi");
            SwingUtilities.invokeLater(() -> {
                if (!dibatalkan) {
                    pemantau.selesai();
                }
            });
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            laporBatal();
        }
    }

    private void kirim(final int persen, final String pesan) {
        SwingUtilities.invokeLater(() -> {
            if (!dibatalkan) {
                pemantau.kemajuan(persen, pesan);
            }
        });
    }

    private void laporBatal() {
        SwingUtilities.invokeLater(() -> pemantau.dibatalkan());
    }

    public void batalkan() {
        dibatalkan = true;
        interrupt();
    }
}
