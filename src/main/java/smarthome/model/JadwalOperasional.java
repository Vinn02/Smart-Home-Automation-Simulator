package smarthome.model;

import java.util.regex.Pattern;

/**
 * Menyimpan jadwal nyala dan mati perangkat dengan validasi format HH:mm (00:00 - 23:59).
 */
public class JadwalOperasional {
    private static final Pattern FORMAT_WAKTU = Pattern.compile("^([01]\\d|2[0-3]):([0-5]\\d)$");

    private String jamNyala;
    private String jamMati;
    private boolean statusAktif;

    public JadwalOperasional(String jamNyala, String jamMati) {
        this(jamNyala, jamMati, true);
    }

    public JadwalOperasional(String jamNyala, String jamMati, boolean statusAktif) {
        setJamNyala(jamNyala);
        setJamMati(jamMati);
        this.statusAktif = statusAktif;
    }

    public static boolean isValidFormatWaktu(String waktu) {
        return waktu != null && FORMAT_WAKTU.matcher(waktu.trim()).matches();
    }

    public String getJamNyala() {
        return jamNyala;
    }

    public void setJamNyala(String jamNyala) {
        if (!isValidFormatWaktu(jamNyala)) {
            throw new IllegalArgumentException(
                "Format jam nyala tidak valid! Gunakan format HH:mm (00:00 - 23:59)."
            );
        }
        this.jamNyala = jamNyala.trim();
    }

    public String getJamMati() {
        return jamMati;
    }

    public void setJamMati(String jamMati) {
        if (!isValidFormatWaktu(jamMati)) {
            throw new IllegalArgumentException(
                "Format jam mati tidak valid! Gunakan format HH:mm (00:00 - 23:59)."
            );
        }
        this.jamMati = jamMati.trim();
    }

    public boolean isStatusAktif() {
        return statusAktif;
    }

    @Override
    public String toString() {
        return jamNyala + " - " + jamMati + (statusAktif ? " (Aktif)" : " (Nonaktif)");
    }
}
