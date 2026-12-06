package smarthome.model;

/**
 * Mendefinisikan pemicu, nilai ambang, dan aksi otomatis sistem.
 */
public class AturanOtomatisasi {
    private String kodeAturan;
    private String kondisiPemicu;
    private double nilaiAmbang;
    private String aksiOtomatis;
    private boolean aktif;

    public AturanOtomatisasi(String kodeAturan, String kondisiPemicu,
                             double nilaiAmbang, String aksiOtomatis, boolean aktif) {
        this.kodeAturan = kodeAturan;
        this.kondisiPemicu = kondisiPemicu;
        this.nilaiAmbang = nilaiAmbang;
        this.aksiOtomatis = aksiOtomatis;
        this.aktif = aktif;
    }

    public String getKodeAturan() {
        return kodeAturan;
    }

    public String getKondisiPemicu() {
        return kondisiPemicu;
    }

    public double getNilaiAmbang() {
        return nilaiAmbang;
    }

    public String getAksiOtomatis() {
        return aksiOtomatis;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }
}
