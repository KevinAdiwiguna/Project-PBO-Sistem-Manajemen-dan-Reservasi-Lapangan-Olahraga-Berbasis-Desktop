package sportcenter.ui;

import java.awt.Color;
import java.awt.Font;

/** Warna dan font yang dipakai seluruh aplikasi. */
public final class Theme {

    public static final Color BG = new Color(0xF4F6FA);
    public static final Color SURFACE = Color.WHITE;
    public static final Color INK = new Color(0x172033);
    public static final Color NAVY = new Color(0x0B1524);
    public static final Color BLUE = new Color(0x005EC9);
    public static final Color BLUE_SOFT = new Color(0xE8F0FC);
    public static final Color GOLD = new Color(0xFFCC00);
    public static final Color BORDER = new Color(0xD7DEEA);
    public static final Color MUTED = new Color(0x5B6B80);
    public static final Color MUTED_SOFT = new Color(0x96A2B3);
    public static final Color GREEN = new Color(0x0F8A4B);
    public static final Color GREEN_SOFT = new Color(0xE6F5EC);
    public static final Color RED = new Color(0xB91C1E);
    public static final Color RED_SOFT = new Color(0xFBEAEA);
    public static final Color AMBER = new Color(0xA45B08);

    private Theme() {
    }

    public static Font font(int gaya, int ukuran) {
        return new Font(Font.SANS_SERIF, gaya, ukuran);
    }

    public static Font mono(int gaya, int ukuran) {
        return new Font(Font.MONOSPACED, gaya, ukuran);
    }

    /** Dipanggil di awal; disediakan agar mudah ditambah nanti. */
    public static void muat() {
        // Tidak ada font eksternal pada versi sederhana ini.
    }
}
