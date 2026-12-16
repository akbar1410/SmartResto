package com.mycompany.smartresto;

import java.net.URL;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

public class LoginController {

    @FXML private TextField tfUsername;
    @FXML private PasswordField pfPassword;
    @FXML private Label lblLoginError;

    @FXML
    public void initialize() {
        tfUsername.setText("admin");
    }

    @FXML
    private void handleKeyLogin(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            handleLogin();
        } else if (event.getCode() == KeyCode.ESCAPE) {
            handleResetLogin();
        }
    }

    @FXML
    private void handleResetLogin() {
        tfUsername.clear();
        pfPassword.clear();
        lblLoginError.setText("");
        tfUsername.requestFocus();
    }

    @FXML
    private void handleLogin() {
        String user = tfUsername.getText().trim();
        String pass = pfPassword.getText().trim();

        if (user.isEmpty() || pass.isEmpty()) {
            lblLoginError.setText("Username dan password wajib diisi!");
            return;
        }

        if (user.equals("admin") && pass.equals("1234")) {
            try {
                URL dashUrl = SmartResto.cariResourceFxml("DashboardView.fxml");
                if (dashUrl == null) {
                    throw new IllegalStateException("File DashboardView.fxml tidak ditemukan di resources");
                }
                FXMLLoader loader = new FXMLLoader(dashUrl);
                Parent root = loader.load();

                DashboardController controller = loader.getController();
                controller.setNamaPetugas(user);

                Stage stage = (Stage) tfUsername.getScene().getWindow();
                Scene scene = new Scene(root, 1040, 660);
                scene.getAccelerators().put(
                    KeyCombination.keyCombination("Ctrl+S"),
                    controller::handleSimpanBiner
                );

                stage.setOnCloseRequest(ev -> {
                    ev.consume();
                    if (DialogHelper.tampilkanKonfirmasi("Keluar Aplikasi", "Simpan data SmartResto sebelum keluar?")) {
                        controller.handleSimpanBiner();
                    }
                    stage.close();
                });

                stage.setTitle("SmartResto — Aplikasi Manajemen Restoran (Modul 14)");
                stage.setScene(scene);
                stage.centerOnScreen();
            } catch (Exception e) {
                DialogHelper.tampilkanError("Gagal Membuka Dashboard", e.getMessage());
            }
        } else {
            lblLoginError.setText("Username atau password salah!");
            pfPassword.clear();
        }
    }
}
