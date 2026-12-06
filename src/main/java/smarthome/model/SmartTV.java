package smarthome.model;

/**
 * Representasi perangkat hiburan SmartTV.
 */
public class SmartTV extends PerangkatElektronik {
    private int volume; // 0 - 100
    private String saluranAktif;

    public SmartTV(String idPerangkat, String namaPerangkat, double dayaWatt) {
        this(idPerangkat, namaPerangkat, dayaWatt, 50, "HDMI 1");
    }

    public SmartTV(String idPerangkat, String namaPerangkat, double dayaWatt,
                   int volume, String saluranAktif) {
        super(idPerangkat, namaPerangkat, dayaWatt);
        setVolume(volume);
        setSaluranAktif(saluranAktif);
    }

    public int getVolume() {
        return volume;
    }

    public void setVolume(int volume) {
        if (volume < 0 || volume > 100) {
            throw new IllegalArgumentException("Volume SmartTV harus berada pada rentang 0 hingga 100.");
        }
        this.volume = volume;
    }

    public String getSaluranAktif() {
        return saluranAktif;
    }

    public void setSaluranAktif(String saluranAktif) {
        if (saluranAktif == null || saluranAktif.trim().isEmpty()) {
            throw new IllegalArgumentException("Saluran aktif SmartTV tidak boleh kosong.");
        }
        this.saluranAktif = saluranAktif.trim();
    }

    @Override
    public double hitungDayaAktual() {
        return isStatusNyala() ? getDayaWatt() : 0.0;
    }

    @Override
    public void aktifkanModeHemat() {
        matikan();
    }

    @Override
    public String getTipePerangkat() {
        return "SmartTV";
    }

    @Override
    public String getInfoParameter() {
        return "Volume: " + volume + ", Saluran: " + saluranAktif;
    }

    @Override
    public String serializeParameter() {
        return volume + ";" + saluranAktif.replace(";", ",");
    }

    @Override
    public void deserializeParameter(String data) {
        if (data == null || data.isEmpty()) {
            return;
        }
        String[] parts = data.split(";", 2);
        if (parts.length >= 2) {
            setVolume(Integer.parseInt(parts[0].trim()));
            setSaluranAktif(parts[1].trim());
        }
    }
}
