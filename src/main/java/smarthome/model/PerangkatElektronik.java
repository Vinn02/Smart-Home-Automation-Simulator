package smarthome.model;

/**
 * Kelas abstrak induk untuk seluruh perangkat elektronik rumah pintar.
 */
public abstract class PerangkatElektronik implements HematEnergi {
    private String idPerangkat;
    private String namaPerangkat;
    private boolean statusNyala;
    private double dayaWatt;
    private JadwalOperasional jadwal;

    public PerangkatElektronik(String idPerangkat, String namaPerangkat, double dayaWatt) {
        if (idPerangkat == null || idPerangkat.trim().isEmpty()) {
            throw new IllegalArgumentException("ID perangkat tidak boleh kosong.");
        }
        this.idPerangkat = idPerangkat.trim();
        setNamaPerangkat(namaPerangkat);
        setDayaWatt(dayaWatt);
        this.statusNyala = false;
        this.jadwal = null;
    }

    public void nyalakan() {
        this.statusNyala = true;
    }

    public void matikan() {
        this.statusNyala = false;
    }

    public String getIdPerangkat() {
        return idPerangkat;
    }

    public String getNamaPerangkat() {
        return namaPerangkat;
    }

    public void setNamaPerangkat(String namaPerangkat) {
        if (namaPerangkat == null || namaPerangkat.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama perangkat tidak boleh kosong.");
        }
        this.namaPerangkat = namaPerangkat.trim();
    }

    public boolean isStatusNyala() {
        return statusNyala;
    }

    public double getDayaWatt() {
        return dayaWatt;
    }

    public void setDayaWatt(double dayaWatt) {
        if (dayaWatt <= 0) {
            throw new IllegalArgumentException("Daya listrik (Watt) harus berupa angka positif (> 0).");
        }
        this.dayaWatt = dayaWatt;
    }

    public JadwalOperasional getJadwal() {
        return jadwal;
    }

    public void setJadwal(JadwalOperasional jadwal) {
        this.jadwal = jadwal;
    }

    public abstract double hitungDayaAktual();

    public abstract String getTipePerangkat();

    public abstract String getInfoParameter();

    public abstract String serializeParameter();

    public abstract void deserializeParameter(String data);
}
