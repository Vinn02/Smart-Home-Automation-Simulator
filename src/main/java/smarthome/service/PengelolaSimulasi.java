package smarthome.service;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import smarthome.model.AC;
import smarthome.model.AturanOtomatisasi;
import smarthome.model.CCTV;
import smarthome.model.JadwalOperasional;
import smarthome.model.Lampu;
import smarthome.model.LogAktivitas;
import smarthome.model.PerangkatElektronik;
import smarthome.model.Ruangan;
import smarthome.model.Rumah;
import smarthome.model.SensorLingkungan;
import smarthome.model.SmartTV;

/**
 * Mengatur logika bisnis simulasi, otomatisasi lingkungan, Eco Mode, log, dan persistensi data.
 */
public class PengelolaSimulasi {
    public static final String DEFAULT_FILE = "data_smarthome.txt";

    private Rumah rumah;
    private SensorLingkungan sensorLingkungan;
    private ArrayList<AturanOtomatisasi> daftarAturan;
    private ArrayList<LogAktivitas> daftarLog;
    private int counterId;

    public PengelolaSimulasi() {
        this.rumah = new Rumah("Smart Home Utama");
        this.sensorLingkungan = new SensorLingkungan(25.0, false);
        this.daftarAturan = new ArrayList<>();
        this.daftarLog = new ArrayList<>();
        this.counterId = 1;
        inisialisasiAturanBawaan();
        catatLog("Sistem Smart Home Automation Simulator siap digunakan.");
    }

    private void inisialisasiAturanBawaan() {
        daftarAturan.add(new AturanOtomatisasi(
            "AB-01A", "Suhu > 30°C", 30.0, "Nyalakan AC (Target 22°C)", true
        ));
        daftarAturan.add(new AturanOtomatisasi(
            "AB-01B", "Suhu < 20°C", 20.0, "Matikan AC Otomatis", true
        ));
        daftarAturan.add(new AturanOtomatisasi(
            "AB-02A", "Cahaya Malam/Gelap", 1.0, "Nyalakan Seluruh Lampu", true
        ));
        daftarAturan.add(new AturanOtomatisasi(
            "AB-02B", "Cahaya Siang/Terang", 0.0, "Matikan Seluruh Lampu", true
        ));
    }

    public Rumah getRumah() {
        return rumah;
    }

    public SensorLingkungan getSensorLingkungan() {
        return sensorLingkungan;
    }

    public ArrayList<AturanOtomatisasi> getDaftarAturan() {
        return daftarAturan;
    }

    public ArrayList<LogAktivitas> getDaftarLog() {
        return daftarLog;
    }

    public Ruangan tambahRuangan(String namaRuangan, int lantai) {
        Ruangan ruangan = rumah.tambahRuangan(namaRuangan, lantai, sensorLingkungan);
        catatLog("Ruangan baru ditambahkan: " + ruangan.getNamaRuangan() + " (Lantai " + lantai + ").");
        return ruangan;
    }

    public boolean hapusRuangan(String namaRuangan) {
        boolean terhapus = rumah.hapusRuangan(namaRuangan);
        if (terhapus) {
            catatLog("Ruangan dihapus: " + namaRuangan + ".");
        }
        return terhapus;
    }

    public Ruangan cariRuangan(String namaRuangan) {
        return rumah.cariRuangan(namaRuangan);
    }

    public PerangkatElektronik tambahPerangkat(String namaRuangan, String tipe,
                                               String namaPerangkat, double dayaWatt) {
        Ruangan ruangan = cariRuangan(namaRuangan);
        if (ruangan == null) {
            throw new IllegalArgumentException("Ruangan '" + namaRuangan + "' tidak ditemukan.");
        }
        if (dayaWatt <= 0) {
            throw new IllegalArgumentException("Daya listrik harus lebih dari 0 Watt.");
        }

        String id = String.format("DEV-%03d", counterId);
        PerangkatElektronik perangkat = buatObjekPerangkat(tipe, id, namaPerangkat, dayaWatt);
        counterId++;

        ruangan.tambahPerangkat(perangkat);
        catatLog("Perangkat ditambahkan ke " + ruangan.getNamaRuangan() + ": "
                + perangkat.getNamaPerangkat() + " (" + perangkat.getTipePerangkat()
                + ", " + dayaWatt + "W, status OFF).");
        return perangkat;
    }

    private PerangkatElektronik buatObjekPerangkat(String tipe, String id, String nama, double dayaWatt) {
        if (tipe == null) {
            throw new IllegalArgumentException("Tipe perangkat tidak boleh kosong.");
        }
        switch (tipe.trim().toLowerCase()) {
            case "lampu":
                return new Lampu(id, nama, dayaWatt);
            case "ac":
                return new AC(id, nama, dayaWatt);
            case "cctv":
                return new CCTV(id, nama, dayaWatt);
            case "smarttv":
            case "smart tv":
                return new SmartTV(id, nama, dayaWatt);
            default:
                throw new IllegalArgumentException("Tipe perangkat tidak dikenali: " + tipe);
        }
    }

    public boolean hapusPerangkat(String namaRuangan, String idPerangkat) {
        Ruangan ruangan = cariRuangan(namaRuangan);
        if (ruangan == null) {
            return false;
        }
        PerangkatElektronik target = ruangan.cariPerangkat(idPerangkat);
        boolean terhapus = ruangan.hapusPerangkat(idPerangkat);
        if (terhapus && target != null) {
            catatLog("Perangkat dihapus dari " + namaRuangan + ": " + target.getNamaPerangkat() + ".");
        }
        return terhapus;
    }

    public void nyalakanPerangkat(PerangkatElektronik perangkat) {
        if (perangkat == null) {
            return;
        }
        perangkat.nyalakan();
        if (rumah.isStatusEcoMode()) {
            perangkat.aktifkanModeHemat();
            catatLog("Perangkat dinyalakan (dengan Eco Mode): " + perangkat.getNamaPerangkat()
                    + " -> " + (perangkat.isStatusNyala() ? "ON" : "OFF")
                    + " (" + String.format("%.1f", perangkat.hitungDayaAktual()) + " W).");
        } else {
            catatLog("Perangkat dinyalakan: " + perangkat.getNamaPerangkat()
                    + " (" + String.format("%.1f", perangkat.hitungDayaAktual()) + " W).");
        }
    }

    public void matikanPerangkat(PerangkatElektronik perangkat) {
        if (perangkat == null) {
            return;
        }
        perangkat.matikan();
        catatLog("Perangkat dimatikan: " + perangkat.getNamaPerangkat() + ".");
    }

    public void toggleStatusPerangkat(PerangkatElektronik perangkat) {
        if (perangkat == null) {
            return;
        }
        if (perangkat.isStatusNyala()) {
            matikanPerangkat(perangkat);
        } else {
            nyalakanPerangkat(perangkat);
        }
    }

    public void ubahParameterLampu(Lampu lampu, int tingkatKecerahan, String warnaCahaya) {
        lampu.setTingkatKecerahan(tingkatKecerahan);
        lampu.setWarnaCahaya(warnaCahaya);
        catatLog("Parameter " + lampu.getNamaPerangkat() + " diubah: " + lampu.getInfoParameter());
    }

    public void ubahParameterAC(AC ac, int suhuTarget, String kecepatanKipas) {
        ac.setSuhuTarget(suhuTarget);
        ac.setKecepatanKipas(kecepatanKipas);
        catatLog("Parameter " + ac.getNamaPerangkat() + " diubah: " + ac.getInfoParameter());
    }

    public void ubahParameterCCTV(CCTV cctv, String resolusiKamera, boolean statusRekam) {
        cctv.setResolusiKamera(resolusiKamera);
        cctv.setStatusRekam(statusRekam);
        catatLog("Parameter " + cctv.getNamaPerangkat() + " diubah: " + cctv.getInfoParameter());
    }

    public void ubahParameterSmartTV(SmartTV tv, int volume, String saluranAktif) {
        tv.setVolume(volume);
        tv.setSaluranAktif(saluranAktif);
        catatLog("Parameter " + tv.getNamaPerangkat() + " diubah: " + tv.getInfoParameter());
    }

    public void kontrolSemuaPerangkatRuangan(String namaRuangan, boolean nyala) {
        Ruangan ruangan = cariRuangan(namaRuangan);
        if (ruangan == null) {
            return;
        }
        for (PerangkatElektronik p : ruangan.getDaftarPerangkat()) {
            if (nyala) {
                p.nyalakan();
                if (rumah.isStatusEcoMode()) {
                    p.aktifkanModeHemat();
                }
            } else {
                p.matikan();
            }
        }
        catatLog("Semua perangkat di " + ruangan.getNamaRuangan()
                + (nyala ? " dinyalakan." : " dimatikan."));
    }

    public void aturJadwal(PerangkatElektronik perangkat, String jamNyala, String jamMati) {
        if (perangkat == null) {
            throw new IllegalArgumentException("Pilih perangkat terlebih dahulu.");
        }
        JadwalOperasional jadwal = new JadwalOperasional(jamNyala, jamMati);
        perangkat.setJadwal(jadwal);
        catatLog("Jadwal operasional ditetapkan pada " + perangkat.getNamaPerangkat()
                + ": " + jadwal.toString() + ".");
    }

    public void aktifkanEcoMode(boolean aktif) {
        rumah.setStatusEcoMode(aktif);
        if (!aktif) {
            catatLog("Mode Hemat Energi (Eco Mode) dinonaktifkan.");
            return;
        }

        double dayaSebelum = hitungTotalDaya();
        int jumlahTerdampak = 0;

        for (Ruangan ruangan : rumah.getDaftarRuangan()) {
            for (PerangkatElektronik perangkat : ruangan.getDaftarPerangkat()) {
                if (perangkat.isStatusNyala()) {
                    perangkat.aktifkanModeHemat();
                    jumlahTerdampak++;
                }
            }
        }

        double dayaSesudah = hitungTotalDaya();
        double penghematan = Math.max(0.0, dayaSebelum - dayaSesudah);
        if (jumlahTerdampak == 0) {
            catatLog("Eco Mode DIAKTIFKAN (belum ada perangkat ON; akan diterapkan pada perangkat berikutnya).");
        } else {
            catatLog(String.format(
                "Eco Mode DIAKTIFKAN pada %d perangkat aktif. Daya: %.1f W -> %.1f W (Hemat %.1f W).",
                jumlahTerdampak, dayaSebelum, dayaSesudah, penghematan
            ));
        }
    }

    public void evaluasiLingkungan(double suhu, boolean kondisiMalam) {
        sensorLingkungan.perbarui(suhu, kondisiMalam);

        AturanOtomatisasi aturanPanas = cariAturan("AB-01A");
        AturanOtomatisasi aturanDingin = cariAturan("AB-01B");
        AturanOtomatisasi aturanMalam = cariAturan("AB-02A");
        AturanOtomatisasi aturanSiang = cariAturan("AB-02B");

        double ambangPanas = aturanPanas.getNilaiAmbang();
        double ambangDingin = aturanDingin.getNilaiAmbang();
        boolean ecoAktif = rumah.isStatusEcoMode();

        int acDinyalakan = 0;
        int acDimatikan = 0;
        int lampuDinyalakan = 0;
        int lampuDimatikan = 0;

        for (Ruangan ruangan : rumah.getDaftarRuangan()) {
            SensorLingkungan sensor = ruangan.getSensorLingkungan();
            double suhuRuang = (sensor != null) ? sensor.getSuhuRuangan() : suhu;
            boolean malamRuang = (sensor != null) ? sensor.isKondisiMalam() : kondisiMalam;

            for (PerangkatElektronik perangkat : ruangan.getDaftarPerangkat()) {
                if (perangkat instanceof AC) {
                    AC ac = (AC) perangkat;
                    if (suhuRuang > ambangPanas && aturanPanas.isAktif()) {
                        ac.nyalakan();
                        ac.setSuhuTarget(22);
                        if (ecoAktif) {
                            ac.aktifkanModeHemat();
                        }
                        acDinyalakan++;
                    } else if (suhuRuang < ambangDingin && aturanDingin.isAktif()) {
                        ac.matikan();
                        acDimatikan++;
                    }
                } else if (perangkat instanceof Lampu) {
                    Lampu lampu = (Lampu) perangkat;
                    if (malamRuang && aturanMalam.isAktif()) {
                        lampu.nyalakan();
                        if (ecoAktif) {
                            lampu.aktifkanModeHemat();
                        }
                        lampuDinyalakan++;
                    } else if (!malamRuang && aturanSiang.isAktif()) {
                        lampu.matikan();
                        lampuDimatikan++;
                    }
                }
            }
        }

        StringBuilder ringkasan = new StringBuilder();
        ringkasan.append(String.format("Otomatisasi lingkungan (Suhu: %.1f°C, Cahaya: %s): ",
                suhu, sensorLingkungan.getLabelCahaya()));
        if (acDinyalakan > 0) {
            ringkasan.append(acDinyalakan).append(ecoAktif ? " AC ON (Eco 25°C); " : " AC ON (22°C); ");
        }
        if (acDimatikan > 0) {
            ringkasan.append(acDimatikan).append(" AC OFF; ");
        }
        if (lampuDinyalakan > 0) {
            ringkasan.append(lampuDinyalakan).append(ecoAktif ? " Lampu ON (Eco 50%); " : " Lampu ON; ");
        }
        if (lampuDimatikan > 0) {
            ringkasan.append(lampuDimatikan).append(" Lampu OFF; ");
        }
        ringkasan.append(String.format("Total daya: %.1f W.", hitungTotalDaya()));

        catatLog(ringkasan.toString());
    }

    private AturanOtomatisasi cariAturan(String kode) {
        for (AturanOtomatisasi a : daftarAturan) {
            if (a.getKodeAturan().equalsIgnoreCase(kode)) {
                return a;
            }
        }
        return null;
    }

    public double hitungTotalDaya() {
        double total = 0.0;
        for (Ruangan ruangan : rumah.getDaftarRuangan()) {
            total += ruangan.hitungDayaRuangan();
        }
        return total;
    }

    public int hitungPerangkatAktif() {
        int count = 0;
        for (Ruangan ruangan : rumah.getDaftarRuangan()) {
            for (PerangkatElektronik perangkat : ruangan.getDaftarPerangkat()) {
                if (perangkat.isStatusNyala()) {
                    count++;
                }
            }
        }
        return count;
    }

    public int hitungTotalPerangkat() {
        int count = 0;
        for (Ruangan ruangan : rumah.getDaftarRuangan()) {
            count += ruangan.getDaftarPerangkat().size();
        }
        return count;
    }

    public void catatLog(String deskripsi) {
        daftarLog.add(new LogAktivitas(deskripsi));
    }

    private String sanitize(String text) {
        return text == null ? "" : text.replace("|", "/").replace("\n", " ").replace("\r", "").trim();
    }

    public void simpanData(String filePath) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("META|" + sanitize(rumah.getNamaRumah()) + "|"
                    + rumah.isStatusEcoMode() + "|"
                    + sensorLingkungan.getSuhuRuangan() + "|"
                    + sensorLingkungan.isKondisiMalam());
            writer.newLine();

            for (AturanOtomatisasi a : daftarAturan) {
                writer.write("ATURAN|" + sanitize(a.getKodeAturan()) + "|" + a.isAktif());
                writer.newLine();
            }

            for (Ruangan ruangan : rumah.getDaftarRuangan()) {
                writer.write("RUANGAN|" + sanitize(ruangan.getNamaRuangan()) + "|" + ruangan.getLantai());
                writer.newLine();

                for (PerangkatElektronik p : ruangan.getDaftarPerangkat()) {
                    String jadwalStr = "NONE";
                    if (p.getJadwal() != null) {
                        JadwalOperasional j = p.getJadwal();
                        jadwalStr = j.getJamNyala() + "-" + j.getJamMati() + "-" + j.isStatusAktif();
                    }
                    writer.write("PERANGKAT|"
                            + sanitize(ruangan.getNamaRuangan()) + "|"
                            + sanitize(p.getTipePerangkat()) + "|"
                            + sanitize(p.getIdPerangkat()) + "|"
                            + sanitize(p.getNamaPerangkat()) + "|"
                            + p.getDayaWatt() + "|"
                            + p.isStatusNyala() + "|"
                            + sanitize(p.serializeParameter()) + "|"
                            + jadwalStr);
                    writer.newLine();
                }
            }
        }
        catatLog("Konfigurasi data berhasil disimpan ke berkas '" + filePath + "'.");
    }

    public void muatData(String filePath) throws IOException {
        File file = new File(filePath);
        if (!file.exists()) {
            throw new IOException("Berkas '" + filePath + "' tidak ditemukan.");
        }

        // Parsing ke objek sementara agar data di memori tidak hilang jika berkas korup
        Rumah rumahBaru = new Rumah(rumah.getNamaRumah());
        SensorLingkungan sensorBaru = new SensorLingkungan(25.0, false);
        Map<String, Boolean> statusAturanBaru = new HashMap<>();
        int maxIdNumber = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split("\\|", -1);
                String jenis = parts[0];

                if ("META".equals(jenis) && parts.length >= 5) {
                    rumahBaru.setNamaRumah(parts[1]);
                    rumahBaru.setStatusEcoMode(Boolean.parseBoolean(parts[2]));
                    double suhu = Double.parseDouble(parts[3]);
                    boolean malam = Boolean.parseBoolean(parts[4]);
                    sensorBaru.perbarui(suhu, malam);
                } else if ("ATURAN".equals(jenis) && parts.length >= 3) {
                    statusAturanBaru.put(parts[1].trim().toUpperCase(), Boolean.parseBoolean(parts[2]));
                } else if ("RUANGAN".equals(jenis) && parts.length >= 3) {
                    String namaRuangan = parts[1];
                    int lantai = Integer.parseInt(parts[2]);
                    if (rumahBaru.cariRuangan(namaRuangan) == null) {
                        rumahBaru.tambahRuangan(namaRuangan, lantai, sensorBaru);
                    }
                } else if ("PERANGKAT".equals(jenis) && parts.length >= 9) {
                    String namaRuangan = parts[1];
                    String tipe = parts[2];
                    String id = parts[3];
                    String nama = parts[4];
                    double daya = Double.parseDouble(parts[5]);
                    boolean nyala = Boolean.parseBoolean(parts[6]);
                    String paramData = parts[7];
                    String jadwalData = parts[8];

                    Ruangan ruangan = rumahBaru.cariRuangan(namaRuangan);
                    if (ruangan == null) {
                        ruangan = rumahBaru.tambahRuangan(namaRuangan, 1, sensorBaru);
                    }

                    PerangkatElektronik p = buatObjekPerangkat(tipe, id, nama, daya);
                    if (nyala) {
                        p.nyalakan();
                    } else {
                        p.matikan();
                    }
                    p.deserializeParameter(paramData);

                    if (!"NONE".equals(jadwalData)) {
                        String[] jp = jadwalData.split("-");
                        if (jp.length >= 3) {
                            p.setJadwal(new JadwalOperasional(jp[0], jp[1], Boolean.parseBoolean(jp[2])));
                        }
                    }

                    ruangan.tambahPerangkat(p);

                    if (id.startsWith("DEV-")) {
                        try {
                            int num = Integer.parseInt(id.substring(4));
                            if (num > maxIdNumber) {
                                maxIdNumber = num;
                            }
                        } catch (NumberFormatException ignored) {
                        }
                    }
                }
            }
        }

        this.rumah = rumahBaru;
        this.sensorLingkungan = sensorBaru;
        for (AturanOtomatisasi a : daftarAturan) {
            Boolean aktif = statusAturanBaru.get(a.getKodeAturan().toUpperCase());
            a.setAktif(aktif != null ? aktif : true);
        }
        this.counterId = maxIdNumber + 1;
        catatLog("Data konfigurasi berhasil dimuat dari berkas '" + filePath + "'.");
    }

    public void muatDataContoh() {
        rumah.clearRuangan();
        rumah.setStatusEcoMode(false);
        counterId = 1;

        tambahRuangan("Ruang Tamu", 1);
        tambahRuangan("Kamar Tidur", 2);
        tambahRuangan("Teras Depan", 1);

        PerangkatElektronik l1 = tambahPerangkat("Ruang Tamu", "Lampu", "Lampu Utama", 100);
        PerangkatElektronik tv1 = tambahPerangkat("Ruang Tamu", "SmartTV", "Smart TV 55 Inch", 150);
        PerangkatElektronik ac1 = tambahPerangkat("Kamar Tidur", "AC", "AC Inverter Kamar", 800);
        PerangkatElektronik l2 = tambahPerangkat("Kamar Tidur", "Lampu", "Lampu Tidur", 40);
        PerangkatElektronik cctv1 = tambahPerangkat("Teras Depan", "CCTV", "CCTV Gerbang", 25);

        nyalakanPerangkat(l1);
        nyalakanPerangkat(tv1);
        nyalakanPerangkat(cctv1);
        aturJadwal(l1, "18:00", "22:00");
        aturJadwal(ac1, "21:00", "05:00");
        aturJadwal(l2, "19:00", "23:00");

        catatLog("Data contoh simulasi rumah pintar berhasil dimuat.");
    }
}
