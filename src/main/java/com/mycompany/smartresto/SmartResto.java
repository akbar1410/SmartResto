package com.mycompany.smartresto;

import com.mycompany.smartresto.controller.DashboardController;
import com.mycompany.smartresto.controller.LoginController;
import com.mycompany.smartresto.model.Restoran;
import com.mycompany.smartresto.view.DialogHelper;
import java.io.IOException;
import java.net.URL;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.stage.Stage;

public class SmartResto extends Application {

    private static final String FXML_LOGIN = "/com/mycompany/smartresto/fxml/LoginView.fxml";
    private static final String FXML_DASHBOARD = "/com/mycompany/smartresto/fxml/DashboardView.fxml";

    private Restoran resto;
    private Stage primaryStage;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        this.resto = new Restoran("SmartResto Way Kanan");
        try {
            resto.muatDataDariFile();
        } catch (IOException | ClassNotFoundException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Peringatan Muat Data",
                    "Gagal memuat data awal dari berkas: " + e.getMessage());
        }

        primaryStage.setOnCloseRequest(event -> {
            try {
                resto.simpanDataKeFile();
            } catch (IOException e) {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Menyimpan",
                        "Data gagal disimpan saat menutup aplikasi: " + e.getMessage());
            }
        });

        tampilkanLogin();
        primaryStage.show();
    }

    private URL lokasiFxml(String path) throws IOException {
        URL url = SmartResto.class.getResource(path);
        if (url == null) {
            throw new IOException("FXML tidak ditemukan di classpath: " + path);
        }
        return url;
    }

    private void tampilkanLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(lokasiFxml(FXML_LOGIN));
            Parent root = loader.load();
            LoginController controller = loader.getController();
            controller.setOnLoginSuccess(this::tampilkanDashboard);

            Scene scene = new Scene(root, 440, 320);
            scene.setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.ESCAPE) {
                    controller.handleShortcutReset();
                }
            });

            primaryStage.setTitle("SmartResto — Login Kasir (Modul 15 MVC)");
            primaryStage.setScene(scene);
            primaryStage.setResizable(false);
            primaryStage.centerOnScreen();
        } catch (Exception e) {
            e.printStackTrace();
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Memuat View",
                    e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    private void tampilkanDashboard(String namaPetugas) {
        try {
            FXMLLoader loader = new FXMLLoader(lokasiFxml(FXML_DASHBOARD));
            Parent root = loader.load();
            DashboardController controller = loader.getController();
            controller.initData(resto, namaPetugas, this::tampilkanLogin);

            Scene scene = new Scene(root, 1040, 660);
            scene.getAccelerators().put(
                    new KeyCodeCombination(KeyCode.S, KeyCombination.CONTROL_DOWN),
                    controller::handleSimpanData
            );

            primaryStage.setTitle("SmartResto — Dashboard Utama (Modul 15 MVC)");
            primaryStage.setScene(scene);
            primaryStage.setResizable(true);
            primaryStage.setMinWidth(860);
            primaryStage.setMinHeight(560);
            primaryStage.centerOnScreen();
        } catch (Exception e) {
            e.printStackTrace();
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Memuat View",
                    e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
