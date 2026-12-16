package com.mycompany.smartresto;

import java.io.File;
import java.util.Scanner;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class SmartResto extends Application {

    private Restoran resto;
    private ListView<String> lvMenu;
    private TextArea taLog;
    private Label lblStatus;

    @Override
    public void start(Stage primaryStage) {
        resto = new Restoran("SmartResto Way Kanan");
        resto.muatDataDariFile();

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #F1F5F9;");

        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(14, 20, 14, 20));
        header.setStyle("-fx-background-color: #0F172A;");
        Label lblJudul = new Label("SMARTRESTO — SISTEM MANAJEMEN MENU & PESANAN (MODUL 13)");
        lblJudul.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #F8FAFC;");
        header.getChildren().add(lblJudul);
        root.setTop(header);

        VBox panelForm = new VBox(8);
        panelForm.setPrefWidth(340);
        panelForm.setPadding(new Insets(16));
        panelForm.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #CBD5E1;");

        Label lblForm = new Label("Tambah Menu Restoran");
        lblForm.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");

        ComboBox<String> cbKategori = new ComboBox<>();
        cbKategori.getItems().addAll("Makanan", "Minuman", "Dessert");
        cbKategori.setValue("Makanan");
        cbKategori.setMaxWidth(Double.MAX_VALUE);

        TextField tfNama = new TextField();
        tfNama.setPromptText("Nama Menu (misal: Nasi Goreng Spesial)");

        TextField tfHarga = new TextField();
        tfHarga.setPromptText("Harga (Rp), lebih dari 0");

        TextField tfDetail = new TextField();
        tfDetail.setPromptText("Makanan/Dessert: true/false | Minuman: Dingin/Panas");

        Button btnTambah = new Button("Tambah Menu");
        btnTambah.setMaxWidth(Double.MAX_VALUE);
        btnTambah.setStyle("-fx-background-color: #2563EB; -fx-text-fill: white; -fx-font-weight: bold;");

        Button btnSimpan = new Button("Simpan Data ke File (.dat)");
        btnSimpan.setMaxWidth(Double.MAX_VALUE);
        btnSimpan.setStyle("-fx-background-color: #334155; -fx-text-fill: white; -fx-font-weight: bold;");

        panelForm.getChildren().addAll(
            lblForm,
            new Label("Kategori Menu:"), cbKategori,
            new Label("Nama Menu:"), tfNama,
            new Label("Harga (Rp):"), tfHarga,
            new Label("Opsi (true/false atau Dingin/Panas):"), tfDetail,
            btnTambah, btnSimpan
        );
        root.setLeft(panelForm);

        VBox panelTengah = new VBox(10);
        panelTengah.setPadding(new Insets(16));

        Label lblDaftar = new Label("Daftar Menu Tersedia:");
        lblDaftar.setStyle("-fx-font-weight: bold; -fx-text-fill: #0F172A;");
        lvMenu = new ListView<>();
        VBox.setVgrow(lvMenu, Priority.ALWAYS);

        Label lblLog = new Label("Riwayat Transaksi Pesanan (log_transaksi_resto.txt):");
        lblLog.setStyle("-fx-font-weight: bold; -fx-text-fill: #0F172A;");
        taLog = new TextArea();
        taLog.setEditable(false);
        taLog.setPrefRowCount(6);

        panelTengah.getChildren().addAll(lblDaftar, lvMenu, lblLog, taLog);
        root.setCenter(panelTengah);

        HBox statusBar = new HBox();
        statusBar.setPadding(new Insets(8, 16, 8, 16));
        statusBar.setStyle("-fx-background-color: #E2E8F0; -fx-border-color: #CBD5E1; -fx-border-width: 1 0 0 0;");
        lblStatus = new Label("Siap digunakan.");
        lblStatus.setStyle("-fx-text-fill: #1E293B;");
        statusBar.getChildren().add(lblStatus);
        root.setBottom(statusBar);

        btnTambah.setOnAction(e -> {
            try {
                String kat = cbKategori.getValue();
                String nama = tfNama.getText().trim();
                double harga = Double.parseDouble(tfHarga.getText().trim());
                String det = tfDetail.getText().trim();

                if (kat.equals("Makanan")) {
                    boolean opsiMakanan = det.isEmpty() || Boolean.parseBoolean(det) || det.equalsIgnoreCase("Pedas");
                    resto.tambahMenu(new Makanan(nama, kat, harga, opsiMakanan));
                } else if (kat.equals("Minuman")) {
                    String varian = det.isEmpty() ? "Dingin" : det;
                    resto.tambahMenu(new Minuman(nama, kat, harga, varian));
                } else {
                    boolean opsiDessert = det.isEmpty() || Boolean.parseBoolean(det) || det.equalsIgnoreCase("Dingin");
                    resto.tambahMenu(new Dessert(nama, kat, harga, opsiDessert));
                }

                segarkanTampilan();
                tfNama.clear();
                tfHarga.clear();
                tfDetail.clear();
                lblStatus.setText("Berhasil menambahkan menu: " + nama + " (Total: " + resto.getJumlahMenu() + ")");
            } catch (Exception ex) {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Input tidak valid: " + ex.getMessage());
                alert.showAndWait();
            }
        });

        btnSimpan.setOnAction(e -> {
            resto.simpanDataKeFile();
            lblStatus.setText("Data SmartResto berhasil disimpan ke data_smartresto.dat!");
        });

        segarkanTampilan();

        Scene scene = new Scene(root, 860, 560);
        primaryStage.setTitle("SmartResto — Aplikasi Manajemen Restoran (Modul 13)");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void segarkanTampilan() {
        lvMenu.getItems().clear();
        for (int i = 0; i < resto.getJumlahMenu(); i++) {
            MenuResto m = resto.getMenuInt(i);
            String baris = String.format("[%s] %s — Rp%.0f", m.getKategori(), m.getNama(), m.getHarga());
            lvMenu.getItems().add(baris);
        }
        taLog.setText(bacaIsiLog());
    }

    private String bacaIsiLog() {
        File fileLog = new File("log_transaksi_resto.txt");
        if (!fileLog.exists()) {
            return "Belum ada riwayat log di log_transaksi_resto.txt";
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

    public static void main(String[] args) {
        launch(args);
    }
}
