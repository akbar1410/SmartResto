# SmartResto — Aplikasi Manajemen Restoran (JavaFX MVC)

Aplikasi desktop berbasis JavaFX untuk mengelola menu restoran (`Makanan`, `Minuman`, `Dessert`), registrasi pelanggan, serta transaksi pesanan dengan penerapan prinsip **Separation of Concerns (SoC)**, arsitektur **Model-View-Controller (MVC)**, dan persistensi data berbasis **File I/O** (`.dat` dan `.txt`).

## Arsitektur Paket (MVC)
- `com.mycompany.smartresto` — Bootstrapper aplikasi (`Launcher`, `SmartResto`) untuk memuat FXML, menyuntikkan Model ke Controller, dan mendaftarkan shortcut `Ctrl+S` serta `ESC`.
- `com.mycompany.smartresto.model` — Entitas domain (`MenuResto`, `Makanan`, `Minuman`, `Dessert`, `Pelanggan`, `DapurUtama`), serta pengelola data dan File I/O (`Restoran`).
- `com.mycompany.smartresto.view` — Utilitas dialog UI (`DialogHelper`) serta berkas antarmuka FXML pada `src/main/resources/com/mycompany/smartresto/fxml/` (`LoginView.fxml`, `DashboardView.fxml`).
- `com.mycompany.smartresto.controller` — Pengendali event, validasi form, dan pembaruan tampilan (`LoginController`, `DashboardController`).
- `com.mycompany.smartresto.test` — Pengujian unit dan integrasi lapisan Model (`ModelTest`).

## Prasyarat Sistem
- Java Development Kit (JDK) sesuai konfigurasi proyek / `pom.xml`
- JavaFX 21 (dikelola melalui Maven)
- Apache Maven / Apache NetBeans IDE

## Cara Menjalankan Aplikasi & Pengujian
1. Jalankan aplikasi melalui `Launcher.java` di NetBeans atau perintah Maven:
   `mvn clean javafx:run`
2. Jalankan `ModelTest.java` dengan opsi VM `-ea` (*Enable Assertions*) untuk menguji lapisan Model tanpa membuka GUI.

