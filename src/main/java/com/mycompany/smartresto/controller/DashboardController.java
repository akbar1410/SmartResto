package com.mycompany.smartresto.controller;

import com.mycompany.smartresto.model.Dessert;
import com.mycompany.smartresto.model.Makanan;
import com.mycompany.smartresto.model.MenuResto;
import com.mycompany.smartresto.model.Minuman;
import com.mycompany.smartresto.model.Pelanggan;
import com.mycompany.smartresto.model.Restoran;
import com.mycompany.smartresto.view.DialogHelper;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javafx.fxml.FXML;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

public class DashboardController {

    private static final String STYLE_ERROR = "-fx-border-color: #DC2626; -fx-border-width: 1.5;";
    private static final List<String> DAFTAR_KATEGORI = List.of("Hidangan Utama", "Minuman Segar", "Penutup", "Paket Hemat");
    private static final List<String> METODE_BAYAR = List.of("QRIS", "Transfer Bank (BRI/BNI)", "Tunai");

    @FXML private Label lblPetugasAktif;
    @FXML private RadioButton rbMakanan;
    @FXML private RadioButton rbMinuman;
    @FXML private RadioButton rbDessert;
    @FXML private TextField tfNamaMenu;
    @FXML private ComboBox<String> cbKategoriSajian;
    @FXML private TextField tfHargaMenu;
    @FXML private Label lblVarian;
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
    @FXML private Label lblErrPelanggan;
    @FXML private ListView<String> lvPelanggan;

    @FXML private ComboBox<String> cbPilihPelanggan;
    @FXML private ComboBox<String> cbPilihMenu;
    @FXML private TextField tfJumlahPorsi;
    @FXML private TextArea taLogTransaksi;

    @FXML private Label lblStatusBar;
    @FXML private Label lblStatistik;

    private Restoran resto;
    private Runnable onLogoutCallback;
    private final List<Integer> indeksTampil = new ArrayList<>();
    private final List<String> idPelangganList = new ArrayList<>();

    @FXML
    public void initialize() {
        cbKategoriSajian.getItems().addAll(DAFTAR_KATEGORI);
        dpTanggalMenu.setValue(LocalDate.now());
    }

    public void initData(Restoran resto, String namaPetugas, Runnable onLogout) {
        this.resto = resto;
        this.onLogoutCallback = onLogout;
        lblPetugasAktif.setText("Kasir: " + namaPetugas);
        if (resto.getJumlahMenu() == 0) {
            isiDataAwal();
        }
        segarkanSemuaTampilan();
    }

    private void isiDataAwal() {
        try {
            resto.tambahMenu(new Makanan("Nasi Goreng Spesial", "Hidangan Utama", 25000, true));
            resto.tambahMenu(new Minuman("Es Kelapa Muda", "Minuman Segar", 15000, "Dingin"));
            resto.tambahMenu(new Dessert("Puding Cokelat Vla", "Penutup", 18000, true));
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Data Awal", e.getMessage());
        }
        try {
            if (resto.getJumlahPelanggan() == 0) {
                resto.tambahPelanggan(new Pelanggan("PLG-01", "Akbar Rido Novanda"));
            }
        } catch (IllegalArgumentException ignored) {
        }
    }

    @FXML
    private void handlePilihJenis() {
        if (rbMakanan.isSelected()) {
            lblVarian.setText("Opsi Pedas:");
            tfVarianMenu.setPromptText("true / false / Pedas");
        } else if (rbMinuman.isSelected()) {
            lblVarian.setText("Varian Suhu:");
            tfVarianMenu.setPromptText("Dingin / Panas");
        } else {
            lblVarian.setText("Opsi Penyajian:");
            tfVarianMenu.setPromptText("true / false / Dingin");
        }
    }

    @FXML
    private void handleSimpanMenu() {
        if (!validasiFormMenu()) {
            return;
        }
        try {
            MenuResto menuBaru = bangunMenuDariForm();
            String nama = menuBaru.getNama();
            resto.tambahMenu(menuBaru);
            segarkanSemuaTampilan();
            handleResetFormMenu();
            lblStatusBar.setText("Menu baru ditambahkan: " + nama);
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Berhasil",
                    "Menu '" + nama + "' berhasil ditambahkan!\nTanggal Rilis: " + dpTanggalMenu.getValue());
        } catch (NumberFormatException e) {
            tfHargaMenu.setStyle(STYLE_ERROR);
            lblErrHarga.setText("Harga harus berupa angka valid!");
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Format Angka Salah", "Pastikan kolom harga diisi angka.");
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Menyimpan Menu", e.getMessage());
        }
    }

    private boolean validasiFormMenu() {
        bersihkanErrorMenu();
        boolean valid = true;
        if (tfNamaMenu.getText().trim().isEmpty()) {
            tfNamaMenu.setStyle(STYLE_ERROR);
            lblErrNama.setText("Nama menu wajib diisi!");
            valid = false;
        }
        if (cbKategoriSajian.getValue() == null || cbKategoriSajian.getValue().isBlank()) {
            cbKategoriSajian.setStyle(STYLE_ERROR);
            lblErrKategori.setText("Kategori sajian wajib dipilih!");
            valid = false;
        }
        if (tfHargaMenu.getText().trim().isEmpty()) {
            tfHargaMenu.setStyle(STYLE_ERROR);
            lblErrHarga.setText("Harga menu wajib diisi!");
            valid = false;
        }
        if (!valid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Input", "Harap lengkapi seluruh kolom yang ditandai merah.");
        }
        return valid;
    }

    private MenuResto bangunMenuDariForm() throws Exception {
        String nama = tfNamaMenu.getText().trim();
        String kategori = cbKategoriSajian.getValue();
        double harga = Double.parseDouble(tfHargaMenu.getText().trim());
        String det = tfVarianMenu.getText().trim();
        boolean spesial = chkRekomendasi.isSelected();

        if (rbMakanan.isSelected()) {
            boolean pedas = det.isEmpty() ? spesial : (Boolean.parseBoolean(det) || det.equalsIgnoreCase("Pedas"));
            return new Makanan(nama, kategori, harga, pedas);
        }
        if (rbMinuman.isSelected()) {
            String varian = det.isEmpty() ? "Dingin" : det;
            return new Minuman(nama, kategori, harga, varian);
        }
        boolean opsiDessert = det.isEmpty() ? spesial : (Boolean.parseBoolean(det) || det.equalsIgnoreCase("Dingin"));
        return new Dessert(nama, kategori, harga, opsiDessert);
    }

    private void bersihkanErrorMenu() {
        tfNamaMenu.setStyle("");
        cbKategoriSajian.setStyle("");
        tfHargaMenu.setStyle("");
        lblErrNama.setText("");
        lblErrKategori.setText("");
        lblErrHarga.setText("");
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
        bersihkanErrorMenu();
        handlePilihJenis();
    }

    @FXML
    private void handleFilterMenu() {
        muatListMenu(tfCariMenu.getText());
    }

    @FXML
    private void handleDoubleClickMenu(MouseEvent event) {
        if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
            int idxList = lvDaftarMenu.getSelectionModel().getSelectedIndex();
            if (idxList >= 0 && idxList < indeksTampil.size()) {
                MenuResto m = resto.getMenuInt(indeksTampil.get(idxList));
                String jenis = m instanceof Makanan ? "Makanan" : (m instanceof Minuman ? "Minuman" : "Dessert");
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Detail Spesifikasi Menu",
                        "Jenis    : " + jenis + "\nNama     : " + m.getNama() + "\nKategori : " + m.getKategori() + "\nHarga    : Rp" + String.format("%.0f", m.getHarga()));
            }
        }
    }

    @FXML
    private void handleUbahHargaDialog() {
        int idxList = lvDaftarMenu.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Pilih Menu", "Pilih salah satu menu pada daftar terlebih dahulu.");
            return;
        }
        int idxAsli = indeksTampil.get(idxList);
        MenuResto m = resto.getMenuInt(idxAsli);
        Optional<String> hasil = DialogHelper.tampilkanInputTeks("Ubah Harga Menu", "Pembaruan Harga",
                "Masukkan harga baru untuk " + m.getNama() + ":", String.format("%.0f", m.getHarga()));
        hasil.ifPresent(val -> {
            try {
                resto.perbaruiHargaMenu(idxAsli, Double.parseDouble(val.trim()));
                segarkanSemuaTampilan();
                lblStatusBar.setText("Harga '" + m.getNama() + "' diperbarui.");
            } catch (Exception e) {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Ubah Harga", e.getMessage());
            }
        });
    }

    @FXML
    private void handleHapusMenu() {
        int idxList = lvDaftarMenu.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Pilih Menu", "Pilih menu yang akan dihapus terlebih dahulu.");
            return;
        }
        int idxAsli = indeksTampil.get(idxList);
        MenuResto m = resto.getMenuInt(idxAsli);
        if (DialogHelper.tampilkanKonfirmasi("Konfirmasi Hapus", "Hapus Menu", "Yakin ingin menghapus menu '" + m.getNama() + "'?")) {
            resto.hapusMenu(idxAsli);
            segarkanSemuaTampilan();
            lblStatusBar.setText("Menu '" + m.getNama() + "' dihapus.");
        }
    }

    @FXML
    private void handleTambahPelanggan() {
        tfIdPelanggan.setStyle("");
        tfNamaPelanggan.setStyle("");
        lblErrPelanggan.setText("");

        String id = tfIdPelanggan.getText().trim();
        String nama = tfNamaPelanggan.getText().trim();
        if (id.isEmpty() || nama.isEmpty()) {
            tfIdPelanggan.setStyle(STYLE_ERROR);
            tfNamaPelanggan.setStyle(STYLE_ERROR);
            lblErrPelanggan.setText("ID dan Nama Pelanggan wajib diisi!");
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Data Belum Lengkap", "ID dan Nama Pelanggan wajib diisi.");
            return;
        }
        try {
            resto.tambahPelanggan(new Pelanggan(id, nama));
            tfIdPelanggan.clear();
            tfNamaPelanggan.clear();
            segarkanSemuaTampilan();
            lblStatusBar.setText("Pelanggan baru ditambahkan: " + nama);
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Pelanggan Terdaftar", "Pelanggan " + nama + " berhasil disimpan.");
        } catch (IllegalArgumentException e) {
            tfIdPelanggan.setStyle(STYLE_ERROR);
            lblErrPelanggan.setText(e.getMessage());
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Pendaftaran Ditolak", e.getMessage());
        }
    }

    @FXML
    private void handleProsesPesanan() {
        int idxPlg = cbPilihPelanggan.getSelectionModel().getSelectedIndex();
        int idxMenu = cbPilihMenu.getSelectionModel().getSelectedIndex();
        String porsiStr = tfJumlahPorsi.getText().trim();

        if (idxPlg < 0 || idxMenu < 0 || porsiStr.isEmpty()) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Form Pesanan Kosong", "Pilih pelanggan, menu, dan isi jumlah porsi.");
            return;
        }
        try {
            int porsi = Integer.parseInt(porsiStr);
            Optional<String> pilihBayar = DialogHelper.tampilkanPilihan("Metode Pembayaran", "Konfirmasi Pembayaran",
                    "Pilih metode pembayaran pesanan:", "QRIS", METODE_BAYAR);
            if (pilihBayar.isPresent()) {
                String struk = resto.prosesPesanan(idPelangganList.get(idxPlg), idxMenu, porsi, pilihBayar.get());
                tfJumlahPorsi.clear();
                segarkanSemuaTampilan();
                lblStatusBar.setText("Transaksi tercatat ke " + Restoran.DEFAULT_FILE_LOG + ".");
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Transaksi Berhasil", "Struk Pesanan", struk);
            }
        } catch (NumberFormatException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Format Angka Salah", "Jumlah porsi harus berupa angka bulat.");
        } catch (IOException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Mencatat Log", e.getMessage());
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Transaksi Gagal", e.getMessage());
        }
    }

    @FXML
    public void handleSimpanData() {
        try {
            resto.simpanDataKeFile();
            lblStatusBar.setText("Data SmartResto tersimpan ke " + Restoran.DEFAULT_FILE_DATABASE + ".");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Penyimpanan Berhasil",
                    "Seluruh data berhasil disimpan ke " + Restoran.DEFAULT_FILE_DATABASE + ".");
        } catch (IOException e) {
            lblStatusBar.setText("Gagal menyimpan data: " + e.getMessage());
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Menyimpan", e.getMessage());
        }
    }

    @FXML
    private void handleLogout() {
        if (DialogHelper.tampilkanKonfirmasi("Konfirmasi Logout", "Keluar dari Dashboard", "Simpan data dan kembali ke halaman login?")) {
            try {
                resto.simpanDataKeFile();
            } catch (IOException e) {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Peringatan Simpan", e.getMessage());
            }
            if (onLogoutCallback != null) {
                onLogoutCallback.run();
            }
        }
    }

    private void segarkanSemuaTampilan() {
        muatListMenu(tfCariMenu.getText());
        cbPilihMenu.getItems().clear();
        for (MenuResto m : resto.getDaftarMenu()) {
            cbPilihMenu.getItems().add(m.getNama() + " (Rp" + String.format("%.0f", m.getHarga()) + ")");
        }

        lvPelanggan.getItems().clear();
        cbPilihPelanggan.getItems().clear();
        idPelangganList.clear();
        for (Pelanggan p : resto.getDaftarPelanggan()) {
            String teks = p.getIdPelanggan() + " - " + p.getNama();
            lvPelanggan.getItems().add(teks);
            cbPilihPelanggan.getItems().add(teks);
            idPelangganList.add(p.getIdPelanggan());
        }

        taLogTransaksi.setText(resto.bacaLogTransaksiTeks());
        lblStatistik.setText("Menu: " + resto.getJumlahMenu() + " | Pelanggan: " + resto.getJumlahPelanggan());
    }

    private void muatListMenu(String kataKunci) {
        lvDaftarMenu.getItems().clear();
        indeksTampil.clear();
        String kunci = (kataKunci == null) ? "" : kataKunci.trim().toLowerCase();
        List<MenuResto> semua = resto.getDaftarMenu();
        for (int i = 0; i < semua.size(); i++) {
            MenuResto m = semua.get(i);
            String baris = formatBarisMenu(m);
            if (kunci.isEmpty() || baris.toLowerCase().contains(kunci)) {
                lvDaftarMenu.getItems().add(baris);
                indeksTampil.add(i);
            }
        }
    }

    private String formatBarisMenu(MenuResto m) {
        String jenis = m instanceof Makanan ? "Makanan" : (m instanceof Minuman ? "Minuman" : "Dessert");
        return String.format("[%s] %-22s | Kategori: %-16s | Harga: Rp%.0f", jenis, m.getNama(), m.getKategori(), m.getHarga());
    }
}
