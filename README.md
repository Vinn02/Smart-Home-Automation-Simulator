# Smart Home Automation Simulator (Tema D02 - UAS PBO 2026)

Aplikasi simulasi rumah pintar berbasis Java Swing yang dibangun mengikuti rancangan OOA & OOD pada Laporan Proyek UAS PBO Universitas Siliwangi.

## Cara Menjalankan Aplikasi

### Opsi 1: Melalui Apache NetBeans (Direkomendasikan)
1. Ekstrak file ZIP ini ke folder komputer Anda.
2. Buka **Apache NetBeans** (pastikan JDK 17 atau lebih baru sudah terpasang).
3. Klik **File -> Open Project...**, lalu pilih folder `SmartHomeAutomationSimulator` (terdeteksi otomatis sebagai proyek Maven karena memiliki `pom.xml`).
4. Klik kanan pada proyek -> **Build** (atau **Run**), lalu pilih main class `smarthome.Main`.

### Opsi 2: Langsung Jalankan Tanpa IDE (1 Klik)
- **Windows:** Klik dua kali file `run_windows.bat`.
- **Linux / macOS:** Jalankan perintah `chmod +x run_linux_mac.sh && ./run_linux_mac.sh`.

### Opsi 3: Jalankan Pengujian Otomatis UJ-01 s/d UJ-10
Setelah kompilasi (`bin/` terbuat), jalankan di terminal:
```bash
java -cp bin smarthome.TestRunner
```

## Pemetaan Konsep PBO untuk BAB IV Laporan
- **Class, Object, Constructor:** Semua entitas di `smarthome.model` (`Rumah`, `Ruangan`, `PerangkatElektronik`, `Lampu`, `AC`, `CCTV`, `SmartTV`, `JadwalOperasional`, `SensorLingkungan`, `AturanOtomatisasi`, `LogAktivitas`).
- **Encapsulation:** Atribut `private` dengan *getter* dan *setter* bervalidasi (`setDayaWatt`, `setSuhuTarget`, `setTingkatKecerahan`, `setJamNyala`).
- **Abstraction:** `abstract class PerangkatElektronik` dan `interface HematEnergi`.
- **Inheritance:** `Lampu`, `AC`, `CCTV`, dan `SmartTV` mewarisi (`extends`) `PerangkatElektronik`.
- **Polymorphism:** Method *overriding* `hitungDayaAktual()` dan `aktifkanModeHemat()` yang dipanggil secara polimorfik melalui referensi `PerangkatElektronik` di `PengelolaSimulasi.aktifkanEcoMode()`.
- **Relasi Antarkelas:**
  - *Composition:* `Rumah` menginstansiasi `ArrayList<Ruangan>` di dalam *constructor*.
  - *Aggregation:* `Ruangan.tambahPerangkat(PerangkatElektronik)` menerima objek dari luar kelas.
  - *Association:* `PerangkatElektronik` dengan `JadwalOperasional`; `Ruangan` dengan `SensorLingkungan`.
- **Collection & Exception Handling:** `ArrayList`, blok `try-catch`, `IllegalArgumentException`, dan `NumberFormatException`.
- **Persistence:** `BufferedWriter` & `BufferedReader` pada file lokal `data_smarthome.txt`.
