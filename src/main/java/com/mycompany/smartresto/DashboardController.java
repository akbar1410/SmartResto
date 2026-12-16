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
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

public class DashboardController {

    @FXML private Label lblPetugasAktif;
    @FXML private RadioButton rbMakanan;
    @FXML private RadioButton rbMinuman;
    @FXML private RadioButton rbDessert;
    @FXML private TextField tfNamaMenu;
    @FXML private ComboBox<String> cbKategoriSajian;
    @FXML private TextField tfHargaMenu;
    @FXML private TextField tfVarianMenu;
    @FXML private DatePicker dpTanggalMenu;
    @FXML private TextArea taCatatanMenu;
    @FXML private CheckBox chkRekomendasi;
    @FXML private Label lblErrNama;
    @FXML private Label lblErrKategori;
    @FXML private Label lblErrHarga;

    @FXML private TextField tfCariMenu;
    @FXML private ListView<String> lvDaftarMenu;

    @FXML private TextField tfIdPelanggan;
    @FXML private TextField tfNamaPelanggan;
    @FXML private TextField tfKontakPelanggan;
    @FXML private ListView<String> lvPelanggan;

    @FXML private ComboBox<String> cbPilihPelanggan;
    @FXML private ComboBox<String> cbPilihMenu;
    @FXML private TextField tfJumlahPorsi;
    @FXML private TextArea taLogTransaksi;

    @FXML private Label lblStatusBar;
    @FXML private Label lblStatistik;

    private Restoran resto;
    private List<Pelanggan> listPelangganLokal;
    private static final String STYLE_ERROR = "-fx-border-color: #DC2626; -fx-border-width: 1.5;";

    @FXML
    public void initialize() {
        resto = new Restoran("SmartResto Way Kanan");
        resto.muatDataDariFile();
        listPelangganLokal = new ArrayList<>();

        cbKategoriSajian.getItems().addAll("Hidangan Utama", "Minuman Segar", "Penutup / Dessert", "Paket Hemat");
        dpTanggalMenu.setValue(LocalDate.now());

        if (resto.getJumlahMenu() == 0) {
            try {
                resto.tambahMenu(new Makanan("Nasi Goreng Spesial", "Hidangan Utama", 25000, true));
                resto.tambahMenu(new Minuman("Es Kelapa Muda", "Minuman Segar", 15000, "Dingin"));
                resto.tambahMenu(new Dessert("Puding Cokelat Vla", "Penutup / Dessert", 18000, true));
            } catch (Exception ignored) {
            }
        }

        try {
            Pelanggan pDefault = new Pelanggan("PLG-01", "Akbar Rido Novanda");
            resto.tambahPelanggan(pDefault);
            listPelangganLokal.add(pDefault);
        } catch (Exception ignored) {
        }

        segarkanSemuaTampilan();
    }

    public void setNamaPetugas(String nama) {
        lblPetugasAktif.setText("Kasir: " + nama);
    }

    private boolean validasiFormMenu() {
        boolean valid = true;
        bersihkanErrorForm();

        if (tfNamaMenu.getText().trim().isEmpty()) {
            tfNamaMenu.setStyle(STYLE_ERROR);
            lblErrNama.setText("Nama menu tidak boleh kosong!");
            valid = false;
        }
        if (cbKategoriSajian.getValue() == null || cbKategoriSajian.getValue().trim().isEmpty()) {
            cbKategoriSajian.setStyle(STYLE_ERROR);
            lblErrKategori.setText("Pilih kategori sajian terlebih dahulu!");
            valid = false;
        }
        if (tfHargaMenu.getText().trim().isEmpty()) {
            tfHargaMenu.setStyle(STYLE_ERROR);
            lblErrHarga.setText("Harga menu wajib diisi!");
            valid = false;
        }

        if (!valid) {
            DialogHelper.tampilkanError("Validasi Input", "Harap lengkapi seluruh kolom yang ditandai merah.");
        }
        return valid;
    }

    private void bersihkanErrorForm() {
        tfNamaMenu.setStyle("");
        cbKategoriSajian.setStyle("");
        tfHargaMenu.setStyle("");
        lblErrNama.setText("");
        lblErrKategori.setText("");
        lblErrHarga.setText("");
    }

    @FXML
    private void handleSimpanMenu() {
        if (!validasiFormMenu()) {
            return;
        }

        try {
            String nama = tfNamaMenu.getText().trim();
            String kategori = cbKategoriSajian.getValue();
            double harga = Double.parseDouble(tfHargaMenu.getText().trim());
            String varian = tfVarianMenu.getText().trim();
            LocalDate tgl = dpTanggalMenu.getValue();
            String catatan = taCatatanMenu.getText().trim();
            boolean rek = chkRekomendasi.isSelected();

            MenuResto menuBaru;
            if (rbMakanan.isSelected()) {
                boolean pedas = varian.equalsIgnoreCase("Pedas") || rek;
                menuBaru = new Makanan(nama, kategori, harga, pedas);
            } else if (rbMinuman.isSelected()) {
                menuBaru = new Minuman(nama, kategori, harga, varian.isEmpty() ? "Dingin" : varian);
            } else {
                menuBaru = new Dessert(nama, kategori, harga, rek);
            }

            resto.tambahMenu(menuBaru);
            segarkanSemuaTampilan();
            handleResetFormMenu();

            String info = "Menu '" + nama + "' berhasil ditambahkan!"
                + "\nTanggal Rilis: " + tgl
                + "\nStatus: " + (rek ? "Spesial Chef" : "Reguler")
                + (catatan.isEmpty() ? "" : "\nCatatan: " + catatan);
            DialogHelper.tampilkanInfo("Berhasil", info);
            lblStatusBar.setText("Menu baru ditambahkan: " + nama);
        } catch (NumberFormatException e) {
            tfHargaMenu.setStyle(STYLE_ERROR);
            lblErrHarga.setText("Harga harus berupa angka valid!");
            DialogHelper.tampilkanError("Format Angka Salah", "Pastikan kolom harga diisi angka.");
        } catch (Exception e) {
            DialogHelper.tampilkanError("Gagal Menyimpan Menu", e.getMessage());
        }
    }

    @FXML
    private void handleResetFormMenu() {
        rbMakanan.setSelected(true);
        tfNamaMenu.clear();
        cbKategoriSajian.setValue(null);
        tfHargaMenu.clear();
        tfVarianMenu.clear();
        dpTanggalMenu.setValue(LocalDate.now());
        taCatatanMenu.clear();
        chkRekomendasi.setSelected(true);
        bersihkanErrorForm();
    }

    @FXML
    private void handleFilterMenu(KeyEvent event) {
        String kata = tfCariMenu.getText().trim().toLowerCase();
        lvDaftarMenu.getItems().clear();
        for (int i = 0; i < resto.getJumlahMenu(); i++) {
            MenuResto m = resto.getMenuInt(i);
            String baris = formatBarisMenu(m);
            if (kata.isEmpty() || baris.toLowerCase().contains(kata)) {
                lvDaftarMenu.getItems().add(baris);
            }
        }
    }

    @FXML
    private void handleDoubleClickMenu(MouseEvent event) {
        if (event.getClickCount() == 2) {
            int idx = lvDaftarMenu.getSelectionModel().getSelectedIndex();
            if (idx >= 0 && idx < resto.getJumlahMenu()) {
                MenuResto m = resto.getMenuInt(idx);
                String jenis = m instanceof Makanan ? "Makanan" : (m instanceof Minuman ? "Minuman" : "Dessert");
                String detail = "Jenis Hidangan : " + jenis
                    + "\nNama Menu      : " + m.getNama()
                    + "\nKategori       : " + m.getKategori()
                    + "\nHarga Jual     : Rp" + String.format("%.0f", m.getHarga());
                DialogHelper.tampilkanInfo("Detail Spesifikasi Menu", detail);
            }
        }
    }

    @FXML
    private void handleUbahHargaDialog() {
        int idx = lvDaftarMenu.getSelectionModel().getSelectedIndex();
        if (idx < 0) {
            DialogHelper.tampilkanPeringatan("Pilih Menu", "Pilih salah satu menu pada daftar terlebih dahulu.");
            return;
        }
        MenuResto m = resto.getMenuInt(idx);
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
            "Ubah Harga Menu",
            "Masukkan harga baru untuk " + m.getNama() + ":",
            String.format("%.0f", m.getHarga())
        );
        if (hasil.isPresent()) {
            try {
                double hargaBaru = Double.parseDouble(hasil.get().trim());
                resto.perbaruiHargaMenu(idx, hargaBaru);
                segarkanSemuaTampilan();
                lblStatusBar.setText("Harga '" + m.getNama() + "' diperbarui menjadi Rp" + String.format("%.0f", hargaBaru));
            } catch (Exception e) {
                DialogHelper.tampilkanError("Gagal Ubah Harga", e.getMessage());
            }
        }
    }

    @FXML
    private void handleHapusMenu() {
        int idx = lvDaftarMenu.getSelectionModel().getSelectedIndex();
        if (idx < 0) {
            DialogHelper.tampilkanPeringatan("Pilih Menu", "Pilih menu yang akan dihapus terlebih dahulu.");
            return;
        }
        MenuResto m = resto.getMenuInt(idx);
        if (DialogHelper.tampilkanKonfirmasi("Konfirmasi Hapus", "Yakin ingin menghapus menu '" + m.getNama() + "'?")) {
            try {
                m.setNama("[DIHAPUS] " + m.getNama());
                segarkanSemuaTampilan();
                lblStatusBar.setText("Menu ditandai dihapus.");
            } catch (Exception e) {
                DialogHelper.tampilkanError("Error", e.getMessage());
            }
        }
    }

    @FXML
    private void handleEnterPelanggan(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            handleTambahPelanggan();
        }
    }

    @FXML
    private void handleTambahPelanggan() {
        String id = tfIdPelanggan.getText().trim();
        String nama = tfNamaPelanggan.getText().trim();
        String kontak = tfKontakPelanggan.getText().trim();

        if (id.isEmpty() || nama.isEmpty()) {
            DialogHelper.tampilkanPeringatan("Data Belum Lengkap", "ID dan Nama Pelanggan wajib diisi.");
            return;
        }

        try {
            Pelanggan p = new Pelanggan(id, nama);
            resto.tambahPelanggan(p);
            listPelangganLokal.add(p);
            segarkanSemuaTampilan();
            tfIdPelanggan.clear();
            tfNamaPelanggan.clear();
            tfKontakPelanggan.clear();
            DialogHelper.tampilkanInfo("Pelanggan Terdaftar", "Pelanggan " + nama + " (" + kontak + ") berhasil disimpan.");
            lblStatusBar.setText("Pelanggan baru ditambahkan: " + nama);
        } catch (Exception e) {
            DialogHelper.tampilkanError("Gagal Tambah Pelanggan", e.getMessage());
        }
    }

    @FXML
    private void handleProsesPesanan() {
        String plg = cbPilihPelanggan.getValue();
        int idxMenu = cbPilihMenu.getSelectionModel().getSelectedIndex();
        String porsiStr = tfJumlahPorsi.getText().trim();

        if (plg == null || idxMenu < 0 || porsiStr.isEmpty()) {
            DialogHelper.tampilkanPeringatan("Form Pesanan Kosong", "Pilih pelanggan, menu, dan isi jumlah porsi.");
            return;
        }

        try {
            int porsi = Integer.parseInt(porsiStr);
            if (porsi <= 0) {
                throw new Exception("Jumlah porsi minimal 1!");
            }

            List<String> metode = Arrays.asList("QRIS", "Transfer Bank (BRI/BNI)", "Tunai di Kasir");
            Optional<String> pilihBayar = DialogHelper.tampilkanPilihan(
                "Metode Pembayaran",
                "Pilih metode pembayaran pesanan:",
                metode,
                "QRIS"
            );

            if (pilihBayar.isPresent()) {
                MenuResto m = resto.getMenuInt(idxMenu);
                double total = m.getHarga() * porsi;
                String barisLog = String.format(
                    "[%s] Pelanggan: %s | Menu: %s | Porsi: %d | Total: Rp%.0f | Bayar: %s",
                    LocalDate.now(), plg, m.getNama(), porsi, total, pilihBayar.get()
                );

                try (PrintWriter pw = new PrintWriter(new FileWriter("log_transaksi_resto.txt", true))) {
                    pw.println(barisLog);
                }

                tfJumlahPorsi.clear();
                segarkanSemuaTampilan();
                DialogHelper.tampilkanInfo(
                    "Transaksi Berhasil",
                    "Pesanan berhasil dicatat ke log_transaksi_resto.txt\nTotal Bayar: Rp" + String.format("%.0f", total) + " (" + pilihBayar.get() + ")"
                );
                lblStatusBar.setText("Transaksi tercatat untuk " + plg);
            }
        } catch (NumberFormatException e) {
            DialogHelper.tampilkanError("Format Angka Salah", "Jumlah porsi harus berupa bilangan bulat.");
        } catch (Exception e) {
            DialogHelper.tampilkanError("Transaksi Gagal", e.getMessage());
        }
    }

    @FXML
    public void handleSimpanBiner() {
        resto.simpanDataKeFile();
        lblStatusBar.setText("Data SmartResto tersimpan ke data_smartresto.dat.");
    }

    @FXML
    private void handleLogout() {
        if (DialogHelper.tampilkanKonfirmasi("Konfirmasi Logout", "Kembali ke halaman login?")) {
            try {
                URL loginUrl = SmartResto.cariResourceFxml("LoginView.fxml");
                Parent root = FXMLLoader.load(loginUrl);
                Stage stage = (Stage) lblPetugasAktif.getScene().getWindow();
                stage.setScene(new Scene(root, 440, 340));
                stage.centerOnScreen();
            } catch (Exception e) {
                DialogHelper.tampilkanError("Gagal Logout", e.getMessage());
            }
        }
    }

    private String formatBarisMenu(MenuResto m) {
        String jenis = m instanceof Makanan ? "Makanan" : (m instanceof Minuman ? "Minuman" : "Dessert");
        return String.format("[%s] %-22s | Kategori: %-16s | Harga: Rp%.0f", jenis, m.getNama(), m.getKategori(), m.getHarga());
    }

    private void segarkanSemuaTampilan() {
        lvDaftarMenu.getItems().clear();
        cbPilihMenu.getItems().clear();
        for (int i = 0; i < resto.getJumlahMenu(); i++) {
            MenuResto m = resto.getMenuInt(i);
            lvDaftarMenu.getItems().add(formatBarisMenu(m));
            cbPilihMenu.getItems().add(m.getNama() + " (Rp" + String.format("%.0f", m.getHarga()) + ")");
        }

        lvPelanggan.getItems().clear();
        cbPilihPelanggan.getItems().clear();
        for (Pelanggan p : listPelangganLokal) {
            String teks = p.getIdPelanggan() + " - " + p.getNama();
            lvPelanggan.getItems().add(teks);
            cbPilihPelanggan.getItems().add(teks);
        }

        taLogTransaksi.setText(bacaIsiLog());
        lblStatistik.setText("Menu: " + resto.getJumlahMenu() + " | Pelanggan: " + listPelangganLokal.size());
    }

    private String bacaIsiLog() {
        File fileLog = new File("log_transaksi_resto.txt");
        if (!fileLog.exists()) {
            return "Belum ada riwayat transaksi di log_transaksi_resto.txt";
        }
        StringBuilder sb = new StringBuilder();
        try (Scanner sc = new Scanner(fileLog)) {
            while (sc.hasNextLine()) {
                sb.append(sc.nextLine()).append("\n");
            }
        } catch (Exception e) {
            return "Gagal membaca file log: " + e.getMessage();
        }
        return sb.toString();
    }
}
