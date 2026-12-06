package smarthome.model;

/**
 * Representasi perangkat Lampu pintar (Smart Light).
 */
public class Lampu extends PerangkatElektronik {
    private int tingkatKecerahan; // 0 - 100 (%)
    private String warnaCahaya;

    public Lampu(String idPerangkat, String namaPerangkat, double dayaWatt) {
        this(idPerangkat, namaPerangkat, dayaWatt, 100, "Putih Hangat");
    }

    public Lampu(String idPerangkat, String namaPerangkat, double dayaWatt,
                 int tingkatKecerahan, String warnaCahaya) {
        super(idPerangkat, namaPerangkat, dayaWatt);
        setTingkatKecerahan(tingkatKecerahan);
        setWarnaCahaya(warnaCahaya);
    }

    public int getTingkatKecerahan() {
        return tingkatKecerahan;
    }

    public void setTingkatKecerahan(int tingkatKecerahan) {
        if (tingkatKecerahan < 0 || tingkatKecerahan > 100) {
            throw new IllegalArgumentException("Tingkat kecerahan lampu harus antara 0% hingga 100%.");
        }
        this.tingkatKecerahan = tingkatKecerahan;
    }

    public String getWarnaCahaya() {
        return warnaCahaya;
    }

    public void setWarnaCahaya(String warnaCahaya) {
        if (warnaCahaya == null || warnaCahaya.trim().isEmpty()) {
            throw new IllegalArgumentException("Warna cahaya tidak boleh kosong.");
        }
        this.warnaCahaya = warnaCahaya.trim();
    }

    @Override
    public double hitungDayaAktual() {
        if (!isStatusNyala()) {
            return 0.0;
        }
        return getDayaWatt() * (tingkatKecerahan / 100.0);
    }

    @Override
    public void aktifkanModeHemat() {
        if (isStatusNyala()) {
            setTingkatKecerahan(50);
        }
    }

    @Override
    public String getTipePerangkat() {
        return "Lampu";
    }

    @Override
    public String getInfoParameter() {
        return "Kecerahan: " + tingkatKecerahan + "%, Warna: " + warnaCahaya;
    }

    @Override
    public String serializeParameter() {
        return tingkatKecerahan + ";" + warnaCahaya.replace(";", ",");
    }

    @Override
    public void deserializeParameter(String data) {
        if (data == null || data.isEmpty()) {
            return;
        }
        String[] parts = data.split(";", 2);
        if (parts.length >= 2) {
            setTingkatKecerahan(Integer.parseInt(parts[0].trim()));
            setWarnaCahaya(parts[1].trim());
        }
    }
}
