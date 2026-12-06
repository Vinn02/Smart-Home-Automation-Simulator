package smarthome.model;

/**
 * Representasi perangkat Air Conditioner (AC).
 */
public class AC extends PerangkatElektronik {
    private int suhuTarget; // 16 - 30 C
    private String kecepatanKipas;

    public AC(String idPerangkat, String namaPerangkat, double dayaWatt) {
        this(idPerangkat, namaPerangkat, dayaWatt, 24, "Sedang");
    }

    public AC(String idPerangkat, String namaPerangkat, double dayaWatt,
              int suhuTarget, String kecepatanKipas) {
        super(idPerangkat, namaPerangkat, dayaWatt);
        setSuhuTarget(suhuTarget);
        setKecepatanKipas(kecepatanKipas);
    }

    public int getSuhuTarget() {
        return suhuTarget;
    }

    public void setSuhuTarget(int suhuTarget) {
        if (suhuTarget < 16 || suhuTarget > 30) {
            throw new IllegalArgumentException("Suhu target AC harus berada pada rentang 16°C hingga 30°C.");
        }
        this.suhuTarget = suhuTarget;
    }

    public String getKecepatanKipas() {
        return kecepatanKipas;
    }

    public void setKecepatanKipas(String kecepatanKipas) {
        if (kecepatanKipas == null || kecepatanKipas.trim().isEmpty()) {
            throw new IllegalArgumentException("Kecepatan kipas AC tidak boleh kosong.");
        }
        this.kecepatanKipas = kecepatanKipas.trim();
    }

    @Override
    public double hitungDayaAktual() {
        if (!isStatusNyala()) {
            return 0.0;
        }
        // Suhu >= 25 C menghemat konsumsi daya kompresor sebesar 25%
        if (suhuTarget >= 25) {
            return getDayaWatt() * 0.75;
        }
        return getDayaWatt();
    }

    @Override
    public void aktifkanModeHemat() {
        if (isStatusNyala()) {
            setSuhuTarget(25);
            setKecepatanKipas("Rendah");
        }
    }

    @Override
    public String getTipePerangkat() {
        return "AC";
    }

    @Override
    public String getInfoParameter() {
        return "Suhu: " + suhuTarget + "°C, Kipas: " + kecepatanKipas;
    }

    @Override
    public String serializeParameter() {
        return suhuTarget + ";" + kecepatanKipas.replace(";", ",");
    }

    @Override
    public void deserializeParameter(String data) {
        if (data == null || data.isEmpty()) {
            return;
        }
        String[] parts = data.split(";", 2);
        if (parts.length >= 2) {
            setSuhuTarget(Integer.parseInt(parts[0].trim()));
            setKecepatanKipas(parts[1].trim());
        }
    }
}
