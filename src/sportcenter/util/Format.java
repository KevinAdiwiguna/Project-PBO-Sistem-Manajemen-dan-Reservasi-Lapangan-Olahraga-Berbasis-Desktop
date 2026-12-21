package sportcenter.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Locale;

/**
 * Kumpulan pembantu format teks: rupiah, tanggal Indonesia, dan jam.
 */
public final class Format {

    private static final String[] HARI = {
            "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu"
    };

    private static final String[] HARI_SINGKAT = {
            "SEN", "SEL", "RAB", "KAM", "JUM", "SAB", "MIN"
    };

    private static final String[] BULAN = {
            "Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    };

    private static final String[] BULAN_SINGKAT = {
            "JAN", "FEB", "MAR", "APR", "MEI", "JUN",
            "JUL", "AGU", "SEP", "OKT", "NOV", "DES"
    };

    private Format() {
    }

    /** 10000 -> "Rp 10.000" */
    public static String rupiah(int nilai) {
        DecimalFormatSymbols simbol = new DecimalFormatSymbols(
                Locale.forLanguageTag("id-ID"));
        simbol.setGroupingSeparator('.');
        DecimalFormat format = new DecimalFormat("#,##0", simbol);
        return "Rp " + format.format(nilai);
    }

    /** 7 -> "07:00" */
    public static String jam(int jam) {
        return String.format("%02d:00", jam);
    }

    /** "Senin, 11 Desember 2026" */
    public static String tanggalPanjang(LocalDate tanggal) {
        return HARI[tanggal.getDayOfWeek().getValue() - 1] + ", "
                + tanggal.getDayOfMonth() + " "
                + BULAN[tanggal.getMonthValue() - 1] + " "
                + tanggal.getYear();
    }

    /** "11 Desember 2026" */
    public static String tanggal(LocalDate tanggal) {
        return tanggal.getDayOfMonth() + " "
                + BULAN[tanggal.getMonthValue() - 1] + " "
                + tanggal.getYear();
    }

    /** "KAM, 11 DES 2026" */
    public static String tanggalRingkas(LocalDate tanggal) {
        return HARI_SINGKAT[tanggal.getDayOfWeek().getValue() - 1] + ", "
                + tanggal.getDayOfMonth() + " "
                + BULAN_SINGKAT[tanggal.getMonthValue() - 1] + " "
                + tanggal.getYear();
    }

    /** "23:15" */
    public static String waktu(LocalTime waktu) {
        return String.format("%02d:%02d", waktu.getHour(), waktu.getMinute());
    }
}
