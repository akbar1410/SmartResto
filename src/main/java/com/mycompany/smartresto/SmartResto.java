package com.mycompany.smartresto;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.net.URL;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class SmartResto extends Application {

    private Restoran resto;
    private List<Pelanggan> daftarPelangganLokal;
    private String namaKasirAktif = "admin";

    private RadioButton rbMakanan;
    private RadioButton rbMinuman;
    private RadioButton rbDessert;
    private ToggleGroup tgJenis;
    private TextField tfNamaMenu;
    private ComboBox<String> cbKategori;
    private TextField tfHargaMenu;
    private TextField tfVarianMenu;
    private DatePicker dpTanggalMenu;
    private TextArea taCatatanMenu;
    private CheckBox chkSpesial;
    private Label lblErrNama;
    private Label lblErrHarga;

    private TextField tfCariMenu;
    private ListView<String> lvDaftarMenu;

    private TextField tfIdPelanggan;
    private TextField tfNamaPelanggan;
    private ListView<String> lvPelanggan;

    private ComboBox<String> cbPilihPelanggan;
    private ComboBox<String> cbPilihMenu;
    private TextField tfJumlahPorsi;
    private TextArea taLogTransaksi;

    private Label lblStatus;
    private Label lblStatistik;

    private static final String STYLE_ERROR = "-fx-border-color: #DC2626; -fx-border-width: 1.5;";

    public static URL cariResourceFxml(String namaFile) {
        String[] kandidat = {
            "/com/mycompany/smartresto/fxml/" + namaFile,
            "/com/mycompany/smartresto/" + namaFile,
            "fxml/" + namaFile,
            namaFile
        };
        for (String path : kandidat) {
            URL url = SmartResto.class.getResource(path);
            if (url != null) {
                return url;
            }
            url = ClassLoader.getSystemResource(path.startsWith("/") ? path.substring(1) : path);
            if (url != null) {
                return url;
            }
        }
        return null;
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        URL loginUrl = cariResourceFxml("LoginView.fxml");
        if (loginUrl != null) {
            Parent root = FXMLLoader.load(loginUrl);
            Scene scene = new Scene(root, 440, 340);
            primaryStage.setTitle("SmartResto — Login Kasir (Modul 14)");
            primaryStage.setScene(scene);
            primaryStage.show();
            return;
        }
        tampilkanHalamanLoginKode(primaryStage);
    }

    private void tampilkanHalamanLoginKode(Stage stage) {
        VBox box = new VBox(12);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(28, 36, 28, 36));
        box.setStyle("-fx-background-color: #F1F5F9; -fx-border-color: #0F172A; -fx-border-width: 2;");

        Label lblJudul = new Label("SMARTRESTO WAY KANAN");
        lblJudul.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");

        Label lblSub = new Label("Login Kasir / Admin Restoran (admin / 1234)");
        lblSub.setStyle("-fx-font-size: 12px; -fx-text-fill: #475569;");

        TextField tfUser = new TextField("admin");
        tfUser.setPromptText("Username");

        PasswordField pfPass = new PasswordField();
        pfPass.setPromptText("Password");

        Label lblErr = new Label("");
        lblErr.setStyle("-fx-text-fill: #DC2626; -fx-font-weight: bold;");

        Button btnMasuk = new Button("Masuk");
        btnMasuk.setPrefWidth(120);
        btnMasuk.setStyle("-fx-background-color: #2563EB; -fx-text-fill: white; -fx-font-weight: bold;");

        Button btnReset = new Button("Reset");
        btnReset.setPrefWidth(120);
        btnReset.setStyle("-fx-background-color: #475569; -fx-text-fill: white;");

        Runnable aksiLogin = () -> {
            String u = tfUser.getText().trim();
            String p = pfPass.getText().trim();
            if (u.equals("admin") && p.equals("1234")) {
                namaKasirAktif = u;
                tampilkanDashboard(stage);
            } else {
                lblErr.setText("Username atau password salah!");
                pfPass.clear();
            }
        };

        btnMasuk.setOnAction(e -> aksiLogin.run());
        btnReset.setOnAction(e -> {
            tfUser.clear();
            pfPass.clear();
            lblErr.setText("");
            tfUser.requestFocus();
        });

        tfUser.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) {
                aksiLogin.run();
            } else if (e.getCode() == KeyCode.ESCAPE) {
                btnReset.fire();
            }
        });
        pfPass.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) {
                aksiLogin.run();
            } else if (e.getCode() == KeyCode.ESCAPE) {
                btnReset.fire();
            }
        });

        box.getChildren().addAll(
            lblJudul,
            lblSub,
            new Label("Username:"), tfUser,
            new Label("Password:"), pfPass,
            lblErr,
            new HBox(12, btnMasuk, btnReset) {{ setAlignment(Pos.CENTER); }}
        );

        stage.setTitle("SmartResto — Login Kasir (Modul 14)");
        stage.setScene(new Scene(box, 440, 340));
        stage.centerOnScreen();
        stage.show();
    }

    private void tampilkanDashboard(Stage primaryStage) {
        resto = new Restoran("SmartResto Way Kanan");
        resto.muatDataDariFile();
        daftarPelangganLokal = new ArrayList<>();

        if (resto.getJumlahMenu() == 0) {
            try {
                resto.tambahMenu(new Makanan("Nasi Goreng Spesial", "Hidangan Utama", 25000, true));
                resto.tambahMenu(new Minuman("Es Kelapa Muda", "Minuman Segar", 15000, "Dingin"));
                resto.tambahMenu(new Dessert("Puding Cokelat Vla", "Penutup", 18000, true));
            } catch (Exception ignored) {
            }
        }

        try {
            Pelanggan pAwal = new Pelanggan("PLG-01", "Akbar Rido Novanda");
            resto.tambahPelanggan(pAwal);
            daftarPelangganLokal.add(pAwal);
        } catch (Exception ignored) {
        }

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #F1F5F9;");

        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(12, 20, 12, 20));
        header.setStyle("-fx-background-color: #0F172A;");
        Label lblJudul = new Label("SMARTRESTO WAY KANAN — MANAJEMEN MENU, PELANGGAN & PESANAN (MODUL 14)");
        lblJudul.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #F8FAFC;");
        Region regHeader = new Region();
        HBox.setHgrow(regHeader, Priority.ALWAYS);
        Label lblKasir = new Label("Kasir: " + namaKasirAktif);
        lblKasir.setStyle("-fx-text-fill: #CBD5E1; -fx-font-weight: bold;");
        Button btnLogout = new Button("Logout");
        btnLogout.setStyle("-fx-background-color: #DC2626; -fx-text-fill: white; -fx-font-weight: bold;");
        btnLogout.setOnAction(e -> {
            if (DialogHelper.tampilkanKonfirmasi("Konfirmasi Logout", "Kembali ke halaman login?")) {
                tampilkanHalamanLoginKode(primaryStage);
            }
        });
        header.getChildren().addAll(lblJudul, regHeader, lblKasir, btnLogout);
        root.setTop(header);

        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab tab1 = new Tab("1. Kelola Menu Restoran", buatTabMenu());
        Tab tab2 = new Tab("2. Registrasi Pelanggan", buatTabPelanggan());
        Tab tab3 = new Tab("3. Transaksi Pesanan & Log", buatTabTransaksi());
        tabPane.getTabs().addAll(tab1, tab2, tab3);
        root.setCenter(tabPane);

        HBox statusBar = new HBox(12);
        statusBar.setAlignment(Pos.CENTER_LEFT);
        statusBar.setPadding(new Insets(8, 16, 8, 16));
        statusBar.setStyle("-fx-background-color: #E2E8F0; -fx-border-color: #CBD5E1; -fx-border-width: 1 0 0 0;");
        lblStatus = new Label("Siap digunakan. Tekan Ctrl+S untuk menyimpan data.");
        lblStatus.setStyle("-fx-text-fill: #1E293B;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        lblStatistik = new Label("Menu: 0 | Pelanggan: 0");
        lblStatistik.setStyle("-fx-font-weight: bold; -fx-text-fill: #0F172A;");
        statusBar.getChildren().addAll(lblStatus, spacer, lblStatistik);
        root.setBottom(statusBar);

        segarkanTampilan();

        Scene scene = new Scene(root, 1020, 640);
        scene.getAccelerators().put(KeyCombination.keyCombination("Ctrl+S"), this::simpanBiner);

        primaryStage.setOnCloseRequest(ev -> {
            ev.consume();
            if (DialogHelper.tampilkanKonfirmasi("Keluar Aplikasi", "Simpan data SmartResto sebelum keluar?")) {
                simpanBiner();
            }
            primaryStage.close();
        });

        primaryStage.setTitle("SmartResto — Aplikasi Manajemen Restoran (Modul 14)");
        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
        primaryStage.show();
    }

    private HBox buatTabMenu() {
        HBox box = new HBox(16);
        box.setPadding(new Insets(16));

        VBox form = new VBox(7);
        form.setPrefWidth(360);
        form.setPadding(new Insets(14));
        form.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #CBD5E1;");

        Label lblForm = new Label("Form Tambah Menu Baru");
        lblForm.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");

        tgJenis = new ToggleGroup();
        rbMakanan = new RadioButton("Makanan");
        rbMakanan.setToggleGroup(tgJenis);
        rbMakanan.setSelected(true);
        rbMinuman = new RadioButton("Minuman");
        rbMinuman.setToggleGroup(tgJenis);
        rbDessert = new RadioButton("Dessert");
        rbDessert.setToggleGroup(tgJenis);
        HBox barisRadio = new HBox(12, rbMakanan, rbMinuman, rbDessert);

        tfNamaMenu = new TextField();
        tfNamaMenu.setPromptText("Contoh: Ayam Bakar Madu");
        lblErrNama = new Label("");
        lblErrNama.setStyle("-fx-text-fill: #DC2626; -fx-font-size: 11px;");

        cbKategori = new ComboBox<>();
        cbKategori.getItems().addAll("Hidangan Utama", "Minuman Segar", "Penutup", "Paket Hemat");
        cbKategori.setValue("Hidangan Utama");
        cbKategori.setMaxWidth(Double.MAX_VALUE);

        tfHargaMenu = new TextField();
        tfHargaMenu.setPromptText("Contoh: 25000");

        tfVarianMenu = new TextField();
        tfVarianMenu.setPromptText("Dingin / Panas / Pedas");

        HBox barisHargaVarian = new HBox(10);
        VBox vHarga = new VBox(3, new Label("Harga (Rp):"), tfHargaMenu);
        VBox vVarian = new VBox(3, new Label("Varian / Suhu:"), tfVarianMenu);
        HBox.setHgrow(vHarga, Priority.ALWAYS);
        HBox.setHgrow(vVarian, Priority.ALWAYS);
        barisHargaVarian.getChildren().addAll(vHarga, vVarian);

        lblErrHarga = new Label("");
        lblErrHarga.setStyle("-fx-text-fill: #DC2626; -fx-font-size: 11px;");

        dpTanggalMenu = new DatePicker(LocalDate.now());
        dpTanggalMenu.setMaxWidth(Double.MAX_VALUE);

        taCatatanMenu = new TextArea();
        taCatatanMenu.setPrefRowCount(2);
        taCatatanMenu.setPromptText("Catatan penyajian...");

        chkSpesial = new CheckBox("Menu Rekomendasi / Spesial Chef");
        chkSpesial.setSelected(true);

        Button btnSimpan = new Button("Simpan Menu");
        btnSimpan.setStyle("-fx-background-color: #2563EB; -fx-text-fill: white; -fx-font-weight: bold;");
        btnSimpan.setOnAction(e -> simpanMenuBaru());

        Button btnReset = new Button("Reset Form");
        btnReset.setStyle("-fx-background-color: #64748B; -fx-text-fill: white;");
        btnReset.setOnAction(e -> resetFormMenu());

        form.getChildren().addAll(
            lblForm,
            new Label("Jenis Hidangan:"), barisRadio,
            new Label("Nama Menu:"), tfNamaMenu, lblErrNama,
            new Label("Kategori Sajian:"), cbKategori,
            barisHargaVarian, lblErrHarga,
            new Label("Tanggal Rilis Menu:"), dpTanggalMenu,
            new Label("Catatan Penyajian:"), taCatatanMenu,
            chkSpesial,
            new HBox(10, btnSimpan, btnReset)
        );

        VBox kanan = new VBox(10);
        kanan.setPadding(new Insets(14));
        kanan.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #CBD5E1;");
        HBox.setHgrow(kanan, Priority.ALWAYS);

        Label lblDaftar = new Label("Daftar Menu Restoran (Double-Click untuk Detail)");
        lblDaftar.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");

        tfCariMenu = new TextField();
        tfCariMenu.setPromptText("Ketik nama atau kategori menu untuk filter langsung...");
        tfCariMenu.setOnKeyReleased(e -> filterMenu());

        lvDaftarMenu = new ListView<>();
        VBox.setVgrow(lvDaftarMenu, Priority.ALWAYS);
        lvDaftarMenu.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                tampilkanDetailMenu();
            }
        });

        Button btnUbahHarga = new Button("Ubah Harga (Dialog)");
        btnUbahHarga.setStyle("-fx-background-color: #0284C7; -fx-text-fill: white; -fx-font-weight: bold;");
        btnUbahHarga.setOnAction(e -> ubahHargaDialog());

        Button btnHapus = new Button("Hapus Terpilih");
        btnHapus.setStyle("-fx-background-color: #DC2626; -fx-text-fill: white; -fx-font-weight: bold;");
        btnHapus.setOnAction(e -> hapusMenuTerpilih());

        kanan.getChildren().addAll(lblDaftar, tfCariMenu, lvDaftarMenu, new HBox(10, btnUbahHarga, btnHapus));
        box.getChildren().addAll(form, kanan);
        return box;
    }

    private HBox buatTabPelanggan() {
        HBox box = new HBox(16);
        box.setPadding(new Insets(16));

        VBox form = new VBox(10);
        form.setPrefWidth(360);
        form.setPadding(new Insets(14));
        form.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #CBD5E1;");

        Label lblJudul = new Label("Registrasi Pelanggan");
        lblJudul.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");

        tfIdPelanggan = new TextField();
        tfIdPelanggan.setPromptText("Contoh: PLG-02");

        tfNamaPelanggan = new TextField();
        tfNamaPelanggan.setPromptText("Contoh: Syahriandy Sai Yahya");
        tfNamaPelanggan.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) {
                tambahPelangganBaru();
            }
        });

        Button btnTambah = new Button("Simpan Pelanggan");
        btnTambah.setStyle("-fx-background-color: #2563EB; -fx-text-fill: white; -fx-font-weight: bold;");
        btnTambah.setOnAction(e -> tambahPelangganBaru());

        form.getChildren().addAll(
            lblJudul,
            new Label("ID Pelanggan:"), tfIdPelanggan,
            new Label("Nama Lengkap:"), tfNamaPelanggan,
            btnTambah
        );

        VBox kanan = new VBox(10);
        kanan.setPadding(new Insets(14));
        kanan.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #CBD5E1;");
        HBox.setHgrow(kanan, Priority.ALWAYS);

        Label lblList = new Label("Daftar Pelanggan Terdaftar");
        lblList.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        lvPelanggan = new ListView<>();
        VBox.setVgrow(lvPelanggan, Priority.ALWAYS);

        kanan.getChildren().addAll(lblList, lvPelanggan);
        box.getChildren().addAll(form, kanan);
        return box;
    }

    private VBox buatTabTransaksi() {
        VBox box = new VBox(12);
        box.setPadding(new Insets(16));

        HBox barInput = new HBox(12);
        barInput.setAlignment(Pos.BOTTOM_LEFT);
        barInput.setPadding(new Insets(14));
        barInput.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #CBD5E1;");

        cbPilihPelanggan = new ComboBox<>();
        cbPilihPelanggan.setPrefWidth(220);
        cbPilihPelanggan.setPromptText("Pilih Pelanggan");

        cbPilihMenu = new ComboBox<>();
        cbPilihMenu.setPrefWidth(220);
        cbPilihMenu.setPromptText("Pilih Menu");

        tfJumlahPorsi = new TextField();
        tfJumlahPorsi.setPrefWidth(95);
        tfJumlahPorsi.setPromptText("Contoh: 2");

        Button btnProses = new Button("Proses Pesanan & Catat Log");
        btnProses.setStyle("-fx-background-color: #16A34A; -fx-text-fill: white; -fx-font-weight: bold;");
        btnProses.setOnAction(e -> prosesPesanan());

        Button btnSimpanDat = new Button("Simpan State (.dat)");
        btnSimpanDat.setStyle("-fx-background-color: #334155; -fx-text-fill: white; -fx-font-weight: bold;");
        btnSimpanDat.setOnAction(e -> simpanBiner());

        barInput.getChildren().addAll(
            new VBox(4, new Label("Pilih Pelanggan:"), cbPilihPelanggan),
            new VBox(4, new Label("Pilih Menu:"), cbPilihMenu),
            new VBox(4, new Label("Jumlah Porsi:"), tfJumlahPorsi),
            btnProses,
            btnSimpanDat
        );

        Label lblLog = new Label("Riwayat Log Transaksi Restoran (log_transaksi_resto.txt):");
        lblLog.setStyle("-fx-font-weight: bold; -fx-text-fill: #0F172A;");

        taLogTransaksi = new TextArea();
        taLogTransaksi.setEditable(false);
        VBox.setVgrow(taLogTransaksi, Priority.ALWAYS);

        box.getChildren().addAll(barInput, lblLog, taLogTransaksi);
        return box;
    }

    private void simpanMenuBaru() {
        tfNamaMenu.setStyle("");
        tfHargaMenu.setStyle("");
        lblErrNama.setText("");
        lblErrHarga.setText("");

        boolean valid = true;
        if (tfNamaMenu.getText().trim().isEmpty()) {
            tfNamaMenu.setStyle(STYLE_ERROR);
            lblErrNama.setText("Nama menu tidak boleh kosong!");
            valid = false;
        }
        if (tfHargaMenu.getText().trim().isEmpty()) {
            tfHargaMenu.setStyle(STYLE_ERROR);
            lblErrHarga.setText("Harga menu wajib diisi!");
            valid = false;
        }
        if (!valid) {
            DialogHelper.tampilkanError("Validasi Input", "Harap lengkapi kolom yang ditandai merah.");
            return;
        }

        try {
            String nama = tfNamaMenu.getText().trim();
            String kategori = cbKategori.getValue() == null ? "Hidangan Utama" : cbKategori.getValue();
            double harga = Double.parseDouble(tfHargaMenu.getText().trim());
            String varian = tfVarianMenu.getText().trim();
            boolean spesial = chkSpesial.isSelected();

            MenuResto item;
            if (rbMakanan.isSelected()) {
                item = new Makanan(nama, kategori, harga, varian.equalsIgnoreCase("Pedas") || spesial);
            } else if (rbMinuman.isSelected()) {
                item = new Minuman(nama, kategori, harga, varian.isEmpty() ? "Dingin" : varian);
            } else {
                item = new Dessert(nama, kategori, harga, spesial);
            }

            resto.tambahMenu(item);
            segarkanTampilan();
            resetFormMenu();
            DialogHelper.tampilkanInfo("Berhasil", "Menu '" + nama + "' berhasil ditambahkan!\nTanggal: " + dpTanggalMenu.getValue());
            lblStatus.setText("Menu baru ditambahkan: " + nama);
        } catch (NumberFormatException ex) {
            tfHargaMenu.setStyle(STYLE_ERROR);
            lblErrHarga.setText("Harga harus berupa angka!");
            DialogHelper.tampilkanError("Format Angka Salah", "Masukkan angka valid untuk harga.");
        } catch (Exception ex) {
            DialogHelper.tampilkanError("Gagal Menyimpan", ex.getMessage());
        }
    }

    private void resetFormMenu() {
        rbMakanan.setSelected(true);
        tfNamaMenu.clear();
        tfHargaMenu.clear();
        tfVarianMenu.clear();
        dpTanggalMenu.setValue(LocalDate.now());
        taCatatanMenu.clear();
        chkSpesial.setSelected(true);
        tfNamaMenu.setStyle("");
        tfHargaMenu.setStyle("");
        lblErrNama.setText("");
        lblErrHarga.setText("");
    }

    private void filterMenu() {
        String kata = tfCariMenu.getText().trim().toLowerCase();
        lvDaftarMenu.getItems().clear();
        for (int i = 0; i < resto.getJumlahMenu(); i++) {
            String baris = formatBarisMenu(resto.getMenuInt(i));
            if (kata.isEmpty() || baris.toLowerCase().contains(kata)) {
                lvDaftarMenu.getItems().add(baris);
            }
        }
    }

    private void tampilkanDetailMenu() {
        int idx = lvDaftarMenu.getSelectionModel().getSelectedIndex();
        if (idx >= 0 && idx < resto.getJumlahMenu()) {
            MenuResto m = resto.getMenuInt(idx);
            String jenis = m instanceof Makanan ? "Makanan" : (m instanceof Minuman ? "Minuman" : "Dessert");
            DialogHelper.tampilkanInfo(
                "Detail Spesifikasi Menu",
                "Jenis    : " + jenis + "\nNama     : " + m.getNama() + "\nKategori : " + m.getKategori() + "\nHarga    : Rp" + String.format("%.0f", m.getHarga())
            );
        }
    }

    private void ubahHargaDialog() {
        int idx = lvDaftarMenu.getSelectionModel().getSelectedIndex();
        if (idx < 0) {
            DialogHelper.tampilkanPeringatan("Pilih Menu", "Pilih salah satu menu terlebih dahulu.");
            return;
        }
        MenuResto m = resto.getMenuInt(idx);
        Optional<String> hasil = DialogHelper.tampilkanInputTeks("Ubah Harga Menu", "Harga baru untuk " + m.getNama() + ":", String.format("%.0f", m.getHarga()));
        if (hasil.isPresent()) {
            try {
                resto.perbaruiHargaMenu(idx, Double.parseDouble(hasil.get().trim()));
                segarkanTampilan();
                lblStatus.setText("Harga '" + m.getNama() + "' diperbarui.");
            } catch (Exception ex) {
                DialogHelper.tampilkanError("Gagal Ubah Harga", ex.getMessage());
            }
        }
    }

    private void hapusMenuTerpilih() {
        int idx = lvDaftarMenu.getSelectionModel().getSelectedIndex();
        if (idx < 0) {
            DialogHelper.tampilkanPeringatan("Pilih Menu", "Pilih menu yang akan dihapus terlebih dahulu.");
            return;
        }
        MenuResto m = resto.getMenuInt(idx);
        if (DialogHelper.tampilkanKonfirmasi("Konfirmasi Hapus", "Hapus menu '" + m.getNama() + "'?")) {
            try {
                m.setNama("[DIHAPUS] " + m.getNama());
                segarkanTampilan();
                lblStatus.setText("Menu ditandai dihapus.");
            } catch (Exception ex) {
                DialogHelper.tampilkanError("Error", ex.getMessage());
            }
        }
    }

    private void tambahPelangganBaru() {
        String id = tfIdPelanggan.getText().trim();
        String nama = tfNamaPelanggan.getText().trim();
        if (id.isEmpty() || nama.isEmpty()) {
            DialogHelper.tampilkanPeringatan("Data Kosong", "ID dan Nama Pelanggan wajib diisi.");
            return;
        }
        try {
            Pelanggan p = new Pelanggan(id, nama);
            resto.tambahPelanggan(p);
            daftarPelangganLokal.add(p);
            tfIdPelanggan.clear();
            tfNamaPelanggan.clear();
            segarkanTampilan();
            DialogHelper.tampilkanInfo("Berhasil", "Pelanggan " + nama + " berhasil ditambahkan.");
            lblStatus.setText("Pelanggan baru: " + nama);
        } catch (Exception ex) {
            DialogHelper.tampilkanError("Gagal", ex.getMessage());
        }
    }

    private void prosesPesanan() {
        String plg = cbPilihPelanggan.getValue();
        int idxMenu = cbPilihMenu.getSelectionModel().getSelectedIndex();
        String porsiStr = tfJumlahPorsi.getText().trim();

        if (plg == null || idxMenu < 0 || porsiStr.isEmpty()) {
            DialogHelper.tampilkanPeringatan("Form Kosong", "Pilih pelanggan, menu, dan jumlah porsi.");
            return;
        }

        try {
            int porsi = Integer.parseInt(porsiStr);
            if (porsi <= 0) {
                throw new Exception("Jumlah porsi minimal 1!");
            }

            List<String> opsiBayar = Arrays.asList("QRIS", "Transfer Bank (BRI/BNI)", "Tunai");
            Optional<String> bayar = DialogHelper.tampilkanPilihan("Metode Pembayaran", "Pilih metode pembayaran:", opsiBayar, "QRIS");

            if (bayar.isPresent()) {
                MenuResto m = resto.getMenuInt(idxMenu);
                double total = m.getHarga() * porsi;
                String log = String.format("[%s] Pelanggan: %s | Menu: %s | Porsi: %d | Total: Rp%.0f | Bayar: %s",
                    LocalDate.now(), plg, m.getNama(), porsi, total, bayar.get());

                try (PrintWriter pw = new PrintWriter(new FileWriter("log_transaksi_resto.txt", true))) {
                    pw.println(log);
                }

                tfJumlahPorsi.clear();
                segarkanTampilan();
                DialogHelper.tampilkanInfo("Transaksi Berhasil", "Tercatat ke log_transaksi_resto.txt\nTotal: Rp" + String.format("%.0f", total));
                lblStatus.setText("Transaksi berhasil dicatat.");
            }
        } catch (NumberFormatException ex) {
            DialogHelper.tampilkanError("Format Angka Salah", "Jumlah porsi harus berupa angka.");
        } catch (Exception ex) {
            DialogHelper.tampilkanError("Transaksi Gagal", ex.getMessage());
        }
    }

    private void simpanBiner() {
        resto.simpanDataKeFile();
        lblStatus.setText("Data tersimpan ke data_smartresto.dat.");
    }

    private String formatBarisMenu(MenuResto m) {
        String jenis = m instanceof Makanan ? "Makanan" : (m instanceof Minuman ? "Minuman" : "Dessert");
        return String.format("[%s] %-20s | Kategori: %-15s | Harga: Rp%.0f", jenis, m.getNama(), m.getKategori(), m.getHarga());
    }

    private void segarkanTampilan() {
        lvDaftarMenu.getItems().clear();
        cbPilihMenu.getItems().clear();
        for (int i = 0; i < resto.getJumlahMenu(); i++) {
            MenuResto m = resto.getMenuInt(i);
            lvDaftarMenu.getItems().add(formatBarisMenu(m));
            cbPilihMenu.getItems().add(m.getNama() + " (Rp" + String.format("%.0f", m.getHarga()) + ")");
        }

        lvPelanggan.getItems().clear();
        cbPilihPelanggan.getItems().clear();
        for (Pelanggan p : daftarPelangganLokal) {
            String teks = p.getIdPelanggan() + " - " + p.getNama();
            lvPelanggan.getItems().add(teks);
            cbPilihPelanggan.getItems().add(teks);
        }

        taLogTransaksi.setText(bacaLog());
        lblStatistik.setText("Menu: " + resto.getJumlahMenu() + " | Pelanggan: " + daftarPelangganLokal.size());
    }

    private String bacaLog() {
        File f = new File("log_transaksi_resto.txt");
        if (!f.exists()) {
            return "Belum ada riwayat transaksi di log_transaksi_resto.txt";
        }
        StringBuilder sb = new StringBuilder();
        try (Scanner sc = new Scanner(f)) {
            while (sc.hasNextLine()) {
                sb.append(sc.nextLine()).append("\n");
            }
        } catch (Exception e) {
            return "Gagal membaca log: " + e.getMessage();
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
