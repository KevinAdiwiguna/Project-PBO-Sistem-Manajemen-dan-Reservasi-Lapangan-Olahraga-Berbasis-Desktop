package sportcenter.util;

import java.time.LocalDateTime;

import javax.swing.SwingUtilities;

/**
 * Thread daemon yang memberi tahu komponen Swing setiap detik.
 * Pembaruan komponen dilakukan lewat EDT (SwingUtilities.invokeLater)
 * agar aman terhadap aturan single-thread Swing.
 */
public class JamDigital extends Thread {

    /** Penerima pembaruan waktu dari thread jam. */
    public interface PenerimaWaktu {
        void waktuBerubah(LocalDateTime waktu);
    }

    private final PenerimaWaktu penerima;
    private volatile boolean berjalan = true;

    public JamDigital(PenerimaWaktu penerima) {
        super("thread-jam-digital");
        this.penerima = penerima;
        setDaemon(true);
    }

    @Override
    public void run() {
        while (berjalan) {
            final LocalDateTime sekarang = LocalDateTime.now();
            SwingUtilities.invokeLater(() -> {
                if (berjalan) {
                    penerima.waktuBerubah(sekarang);
                }
            });
            try {
                Thread.sleep(1000);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    public void hentikan() {
        berjalan = false;
        interrupt();
    }
}
