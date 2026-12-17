package com.mycompany.smartresto.controller;

import java.util.function.Consumer;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    private static final String USERNAME_VALID = "admin";
    private static final String PASSWORD_VALID = "1234";
    private static final String STYLE_BTN_NORMAL = "-fx-background-color: #2563EB; -fx-text-fill: white; -fx-font-weight: bold;";
    private static final String STYLE_BTN_HOVER = "-fx-background-color: #1D4ED8; -fx-text-fill: white; -fx-font-weight: bold;";
    private static final String STYLE_INFO_DEFAULT = "-fx-font-size: 11px; -fx-text-fill: #64748B;";
    private static final String STYLE_INFO_ERROR = "-fx-font-size: 11px; -fx-text-fill: #DC2626; -fx-font-weight: bold;";
    private static final String STYLE_INFO_SHORTCUT = "-fx-font-size: 11px; -fx-text-fill: #0284C7;";

    @FXML private TextField tfUsername;
    @FXML private PasswordField pfPassword;
    @FXML private Button btnLogin;
    @FXML private Button btnReset;
    @FXML private Label lblInfoLogin;

    private Consumer<String> onLoginSuccess;

    @FXML
    public void initialize() {
        tfUsername.setText(USERNAME_VALID);
        btnLogin.setOnMouseEntered(e -> btnLogin.setStyle(STYLE_BTN_HOVER));
        btnLogin.setOnMouseExited(e -> btnLogin.setStyle(STYLE_BTN_NORMAL));
    }

    public void setOnLoginSuccess(Consumer<String> onLoginSuccess) {
        this.onLoginSuccess = onLoginSuccess;
    }

    @FXML
    private void handleLogin() {
        String user = tfUsername.getText().trim();
        String pass = pfPassword.getText();
        if (user.equalsIgnoreCase(USERNAME_VALID) && pass.equals(PASSWORD_VALID)) {
            bersihkanField("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.", STYLE_INFO_DEFAULT);
            if (onLoginSuccess != null) {
                onLoginSuccess.accept(user);
            }
        } else {
            lblInfoLogin.setText("Username atau password salah! Gunakan admin / 1234.");
            lblInfoLogin.setStyle(STYLE_INFO_ERROR);
            pfPassword.clear();
        }
    }

    @FXML
    private void handleReset() {
        bersihkanField("Form login telah direset.", STYLE_INFO_DEFAULT);
        tfUsername.requestFocus();
    }

    public void handleShortcutReset() {
        bersihkanField("Shortcut [ESC] ditekan: Form direset.", STYLE_INFO_SHORTCUT);
    }

    private void bersihkanField(String pesan, String style) {
        tfUsername.clear();
        pfPassword.clear();
        lblInfoLogin.setText(pesan);
        lblInfoLogin.setStyle(style);
    }
}
