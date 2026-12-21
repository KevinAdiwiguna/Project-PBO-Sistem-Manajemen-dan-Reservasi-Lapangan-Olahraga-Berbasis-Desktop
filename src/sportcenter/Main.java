package sportcenter;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import sportcenter.ui.AppFrame;

/**
 * Titik masuk aplikasi UNRAM Sport Center.
 *
 * Cara menjalankan dari folder project:
 *   javac -encoding UTF-8 -d out $(find src -name "*.java")
 *   java -cp out:lib/* sportcenter.Main
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception ignored) {
            // Kalau Nimbus tidak tersedia, Swing memakai look and feel bawaan.
        }

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new AppFrame().setVisible(true);
            }
        });
    }
}
