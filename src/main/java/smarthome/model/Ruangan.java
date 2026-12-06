package smarthome.model;

import java.util.ArrayList;

/**
 * Menampung koleksi perangkat elektronik (Aggregation) dan berasosiasi dengan SensorLingkungan.
 */
public class Ruangan {
    private String namaRuangan;
    private int lantai;
    private ArrayList<PerangkatElektronik> daftarPerangkat;
    private SensorLingkungan sensorLingkungan;

    public Ruangan(String namaRuangan, int lantai, SensorLingkungan sensorLingkungan) {
        setNamaRuangan(namaRuangan);
        setLantai(lantai);
        this.daftarPerangkat = new ArrayList<>();
        this.sensorLingkungan = sensorLingkungan;
    }

    public void tambahPerangkat(PerangkatElektronik perangkat) {
        if (perangkat == null) {
            throw new IllegalArgumentException("Objek perangkat tidak boleh null.");
        }
        daftarPerangkat.add(perangkat);
    }

    public boolean hapusPerangkat(String idPerangkat) {
        return daftarPerangkat.removeIf(p -> p.getIdPerangkat().equalsIgnoreCase(idPerangkat));
    }

    public PerangkatElektronik cariPerangkat(String idPerangkat) {
        for (PerangkatElektronik p : daftarPerangkat) {
            if (p.getIdPerangkat().equalsIgnoreCase(idPerangkat)) {
                return p;
            }
        }
        return null;
    }

    public double hitungDayaRuangan() {
        double total = 0.0;
        for (PerangkatElektronik p : daftarPerangkat) {
            if (p.isStatusNyala()) {
                total += p.hitungDayaAktual();
            }
        }
        return total;
    }

    public String getNamaRuangan() {
        return namaRuangan;
    }

    public void setNamaRuangan(String namaRuangan) {
        if (namaRuangan == null || namaRuangan.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama ruangan tidak boleh kosong.");
        }
        this.namaRuangan = namaRuangan.trim();
    }

    public int getLantai() {
        return lantai;
    }

    public void setLantai(int lantai) {
        if (lantai < 1) {
            throw new IllegalArgumentException("Nomor lantai minimal 1.");
        }
        this.lantai = lantai;
    }

    public ArrayList<PerangkatElektronik> getDaftarPerangkat() {
        return daftarPerangkat;
    }

    public SensorLingkungan getSensorLingkungan() {
        return sensorLingkungan;
    }

    @Override
    public String toString() {
        return namaRuangan + " (Lt. " + lantai + ")";
    }
}
