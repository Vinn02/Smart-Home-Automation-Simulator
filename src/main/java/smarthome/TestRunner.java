package smarthome;

import java.io.File;
import smarthome.model.AC;
import smarthome.model.Lampu;
import smarthome.model.PerangkatElektronik;
import smarthome.model.Ruangan;
import smarthome.service.PengelolaSimulasi;

/**
 * Runner pengujian otomatis untuk 10 skenario Black-Box Testing (UJ-01 hingga UJ-10).
 */
public class TestRunner {
    public static void main(String[] args) {
        PengelolaSimulasi sim = new PengelolaSimulasi();
        System.out.println("=== PENGUJIAN OTOMATIS UJ-01 s/d UJ-10 ===");

        // UJ-01: Menambah ruang baru
        sim.tambahRuangan("Kamar Tidur", 2);
        cek("UJ-01 Menambah ruang baru", sim.cariRuangan("Kamar Tidur") != null);

        // UJ-02: Menambah perangkat elektronik (AC 800W, status awal OFF)
        PerangkatElektronik ac = sim.tambahPerangkat("Kamar Tidur", "AC", "AC Kamar", 800);
        cek("UJ-02 Menambah perangkat AC (OFF)", ac != null && !ac.isStatusNyala());

        // UJ-03: Menyalakan perangkat manual (800W)
        sim.nyalakanPerangkat(ac);
        cek("UJ-03 Menyalakan AC manual (800W)", ac.isStatusNyala() && sim.hitungTotalDaya() == 800.0);

        // UJ-04: Simulasi suhu panas > 30 C
        sim.matikanPerangkat(ac);
        sim.evaluasiLingkungan(33.0, false);
        cek("UJ-04 Simulasi suhu panas 33C (AC ON 22C)",
                ac.isStatusNyala() && ((AC) ac).getSuhuTarget() == 22);

        // UJ-05: Simulasi suhu dingin < 20 C
        sim.evaluasiLingkungan(18.0, false);
        cek("UJ-05 Simulasi suhu dingin 18C (AC OFF)", !ac.isStatusNyala());

        // UJ-06: Simulasi kondisi malam hari
        PerangkatElektronik lampu = sim.tambahPerangkat("Kamar Tidur", "Lampu", "Lampu Kamar", 100);
        sim.evaluasiLingkungan(25.0, true);
        cek("UJ-06 Simulasi malam hari (Lampu ON)", lampu.isStatusNyala());

        // UJ-07: Aktivasi Mode Hemat Energi (Lampu 100W -> 50W, SmartTV 150W -> OFF)
        PerangkatElektronik tv = sim.tambahPerangkat("Kamar Tidur", "SmartTV", "TV Kamar", 150);
        sim.nyalakanPerangkat(tv);
        sim.aktifkanEcoMode(true);
        cek("UJ-07 Aktivasi Eco Mode (TV OFF, Lampu 50W)",
                !tv.isStatusNyala() && lampu.hitungDayaAktual() == 50.0
                && ((Lampu) lampu).getTingkatKecerahan() == 50);

        // UJ-08: Pengaturan jadwal operasional valid (18:00 - 22:00)
        sim.aturJadwal(lampu, "18:00", "22:00");
        cek("UJ-08 Pengaturan jadwal valid",
                lampu.getJadwal() != null && "18:00".equals(lampu.getJadwal().getJamNyala()));

        // UJ-09: Penanganan input daya tidak valid (negatif)
        boolean tertangkapNegatif = false;
        try {
            sim.tambahPerangkat("Kamar Tidur", "Lampu", "Lampu Error", -50);
        } catch (IllegalArgumentException ex) {
            tertangkapNegatif = true;
        }
        cek("UJ-09 Penanganan input daya tidak valid (-50)", tertangkapNegatif);

        // UJ-10: Simpan dan muat data konfigurasi
        boolean simpanMuatValid = false;
        String testFile = "test_smarthome.txt";
        try {
            sim.simpanData(testFile);
            PengelolaSimulasi simBaru = new PengelolaSimulasi();
            simBaru.muatData(testFile);
            Ruangan r = simBaru.cariRuangan("Kamar Tidur");
            simpanMuatValid = (r != null && r.getDaftarPerangkat().size() == 3);
        } catch (Exception ex) {
            ex.printStackTrace();
        } finally {
            File f = new File(testFile);
            if (f.exists()) {
                f.delete();
            }
        }
        cek("UJ-10 Simpan dan muat data konfigurasi", simpanMuatValid);
    }

    private static void cek(String nama, boolean kondisi) {
        System.out.println((kondisi ? "[VALID] " : "[GAGAL] ") + nama);
    }
}
