package smarthome.model;

/**
 * Representasi perangkat kamera pengawas (CCTV).
 */
public class CCTV extends PerangkatElektronik {
    private String resolusiKamera;
    private boolean statusRekam;

    public CCTV(String idPerangkat, String namaPerangkat, double dayaWatt) {
        this(idPerangkat, namaPerangkat, dayaWatt, "1080p", false);
    }

    public CCTV(String idPerangkat, String namaPerangkat, double dayaWatt,
                String resolusiKamera, boolean statusRekam) {
        super(idPerangkat, namaPerangkat, dayaWatt);
        setResolusiKamera(resolusiKamera);
        this.statusRekam = isStatusNyala() && statusRekam;
    }

    @Override
    public void nyalakan() {
        super.nyalakan();
        this.statusRekam = true;
    }

    @Override
    public void matikan() {
        super.matikan();
        this.statusRekam = false;
    }

    public String getResolusiKamera() {
        return resolusiKamera;
    }

    public void setResolusiKamera(String resolusiKamera) {
        if (resolusiKamera == null || resolusiKamera.trim().isEmpty()) {
            throw new IllegalArgumentException("Resolusi kamera tidak boleh kosong.");
        }
        this.resolusiKamera = resolusiKamera.trim();
    }

    public boolean isStatusRekam() {
        return statusRekam;
    }

    public void setStatusRekam(boolean statusRekam) {
        if (statusRekam && !isStatusNyala()) {
            throw new IllegalArgumentException("Perekaman hanya dapat diaktifkan saat CCTV dalam kondisi menyala (ON).");
        }
        this.statusRekam = statusRekam;
    }

    @Override
    public double hitungDayaAktual() {
        return isStatusNyala() ? getDayaWatt() : 0.0;
    }

    @Override
    public void aktifkanModeHemat() {
        // CCTV tetap beroperasi normal saat Eco Mode aktif demi keamanan
        if (isStatusNyala()) {
            this.statusRekam = true;
        }
    }

    @Override
    public String getTipePerangkat() {
        return "CCTV";
    }

    @Override
    public String getInfoParameter() {
        return "Resolusi: " + resolusiKamera + ", Rekam: " + (statusRekam ? "Aktif" : "Mati");
    }

    @Override
    public String serializeParameter() {
        return resolusiKamera.replace(";", ",") + ";" + statusRekam;
    }

    @Override
    public void deserializeParameter(String data) {
        if (data == null || data.isEmpty()) {
            return;
        }
        String[] parts = data.split(";", 2);
        if (parts.length >= 2) {
            setResolusiKamera(parts[0].trim());
            this.statusRekam = isStatusNyala() && Boolean.parseBoolean(parts[1].trim());
        }
    }
}
