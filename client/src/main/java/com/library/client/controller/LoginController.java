package com.library.client.controller;

import com.library.client.ClientApp;
import com.library.client.api.AuthApi;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;

public class LoginController {

    @FXML private TextField loginField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;
    @FXML private ProgressIndicator progress;

    @FXML
    private void onLogin() {
        String login = loginField.getText().trim();
        String password = passwordField.getText();

        if (login.isEmpty() || password.isEmpty()) {
            showError("Введите логин и пароль");
            return;
        }

        errorLabel.setText("");
        progress.setVisible(true);

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                AuthApi.login(login, password);
                return null;
            }
        };

        task.setOnSucceeded(e -> {
            progress.setVisible(false);
            openMainScreen();
        });

        task.setOnFailed(e -> {
            progress.setVisible(false);
            Throwable ex = task.getException();
            String msg = ex != null ? ex.getMessage() : "Ошибка входа";
            if (msg != null && msg.contains("401")) {
                msg = "Неверный логин или пароль";
            }
            showError(msg);
        });

        new Thread(task).start();
    }

    @FXML
    private void onRegister() {
        openRegisterWindow();
    }

    private void showError(String message) {
        errorLabel.setText(message);
    }

    private void openMainScreen() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    ClientApp.class.getResource("/com/library/client/fxml/main.fxml"));
            Parent root = loader.load();
            ClientApp.setScene(root, "Электронная библиотека — Каталог", 1100, 700, true);
        } catch (Exception e) {
            e.printStackTrace();
            showError("Не удалось открыть главный экран: " + e.getMessage());
        }
    }

    private void openRegisterWindow(){
        try {
            FXMLLoader loader = new FXMLLoader(
                    ClientApp.class.getResource("/com/library/client/fxml/register.fxml"));
            Parent root = loader.load();
            ClientApp.setScene(root, "Электронная библиотека — Регистрация", 600, 800, true);
        } catch (Exception e) {
            e.printStackTrace();
            showError("Не удалось открыть экран регистрации: " + e.getMessage());
        }
    }
}