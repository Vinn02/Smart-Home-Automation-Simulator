package smarthome.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Mencatat riwayat aktivitas dan otomatisasi sistem beserta stempel waktu.
 */
public class LogAktivitas {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    private String waktuKejadian;
    private String deskripsiAktivitas;

    public LogAktivitas(String deskripsiAktivitas) {
        this.waktuKejadian = LocalDateTime.now().format(FORMATTER);
        this.deskripsiAktivitas = deskripsiAktivitas;
    }

    public String getWaktuKejadian() {
        return waktuKejadian;
    }

    public String getDeskripsiAktivitas() {
        return deskripsiAktivitas;
    }

    @Override
    public String toString() {
        return "[" + waktuKejadian + "] " + deskripsiAktivitas;
    }
}
