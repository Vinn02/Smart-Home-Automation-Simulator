package smarthome.model;

/**
 * Merepresentasikan parameter simulasi suhu ruangan dan pencahayaan lingkungan.
 */
public class SensorLingkungan {
    public static final double SUHU_MIN = -10.0;
    public static final double SUHU_MAX = 60.0;

    private double suhuRuangan;
    private boolean kondisiMalam;

    public SensorLingkungan(double suhuRuangan, boolean kondisiMalam) {
        perbarui(suhuRuangan, kondisiMalam);
    }

    public void perbarui(double suhu, boolean kondisiMalam) {
        if (suhu < SUHU_MIN || suhu > SUHU_MAX) {
            throw new IllegalArgumentException(
                "Nilai suhu tidak valid! Masukkan suhu dalam rentang -10°C hingga 60°C."
            );
        }
        this.suhuRuangan = suhu;
        this.kondisiMalam = kondisiMalam;
    }

    public double getSuhuRuangan() {
        return suhuRuangan;
    }

    public boolean isKondisiMalam() {
        return kondisiMalam;
    }

    public String getLabelCahaya() {
        return kondisiMalam ? "Malam (Gelap)" : "Siang (Terang)";
    }
}
