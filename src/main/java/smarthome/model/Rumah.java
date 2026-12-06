package smarthome.model;

import java.util.ArrayList;

/**
 * Entitas induk yang mengelola daftar ruangan (Composition) dan status Eco Mode.
 */
public class Rumah {
    private String namaRumah;
    private boolean statusEcoMode;
    private ArrayList<Ruangan> daftarRuangan;

    public Rumah(String namaRumah) {
        if (namaRumah == null || namaRumah.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama rumah tidak boleh kosong.");
        }
        this.namaRumah = namaRumah.trim();
        this.statusEcoMode = false;
        this.daftarRuangan = new ArrayList<>();
    }

    public Ruangan tambahRuangan(String namaRuangan, int lantai, SensorLingkungan sensor) {
        if (cariRuangan(namaRuangan) != null) {
            throw new IllegalArgumentException("Ruangan dengan nama '" + namaRuangan + "' sudah ada.");
        }
        Ruangan ruanganBaru = new Ruangan(namaRuangan, lantai, sensor);
        daftarRuangan.add(ruanganBaru);
        return ruanganBaru;
    }

    public boolean hapusRuangan(String namaRuangan) {
        return daftarRuangan.removeIf(r -> r.getNamaRuangan().equalsIgnoreCase(namaRuangan));
    }

    public Ruangan cariRuangan(String namaRuangan) {
        if (namaRuangan == null) {
            return null;
        }
        for (Ruangan r : daftarRuangan) {
            if (r.getNamaRuangan().equalsIgnoreCase(namaRuangan.trim())) {
                return r;
            }
        }
        return null;
    }

    public void clearRuangan() {
        daftarRuangan.clear();
    }

    public String getNamaRumah() {
        return namaRumah;
    }

    public void setNamaRumah(String namaRumah) {
        if (namaRumah != null && !namaRumah.trim().isEmpty()) {
            this.namaRumah = namaRumah.trim();
        }
    }

    public boolean isStatusEcoMode() {
        return statusEcoMode;
    }

    public void setStatusEcoMode(boolean statusEcoMode) {
        this.statusEcoMode = statusEcoMode;
    }

    public ArrayList<Ruangan> getDaftarRuangan() {
        return daftarRuangan;
    }
}
