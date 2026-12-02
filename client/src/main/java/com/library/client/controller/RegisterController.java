package com.library.client.controller;

import com.library.client.ClientApp;
import com.library.client.api.ApiClient;
import com.library.client.api.AuthApi;
import com.library.common.dto.RegisterRequest;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;

import java.time.LocalDateTime;

public class RegisterController {
    @FXML private TextField lastNameField;
    @FXML private TextField firstNameField;
    @FXML private TextField middleNameField;
    @FXML private TextField birthDayField;
    @FXML private TextField phoneField;
    @FXML private TextField loginField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label errorLabel;
    @FXML private ProgressIndicator progress;

    private static final int NOW_YEAR = LocalDateTime.now().getYear();

    @FXML
    private void onRegister(){
        String login = loginField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String middleName = parseStringOrNull(middleNameField.getText());

        Integer birthYear = parseIntOrNull(birthDayField.getText());

        String phone = parseStringOrNull(phoneField.getText());

        if(login.isEmpty() || password.isEmpty()) {
            showError("Введите логин и пароль");
            return;
        }

        if (firstName.isEmpty() || lastName.isEmpty()){
            showError("Введите фамилию и имя");
            return;
        }

        if (birthYear == null){
            showError("ведите год рождения");
            return;
        }

        if (birthYear < NOW_YEAR-120 || birthYear>NOW_YEAR-6){ // С 6 лет
            showError("Введите корректный год рождения (с 6 лет)");
            return;
        }

        if(!password.equals(confirmPassword)){
            showError("Поле подтверждение пароля должно совпадать с паролем");
            return;
        }

        errorLabel.setText("");
        progress.setVisible(true);

        Task<Void> task = new Task<Void>() {
            @Override
            protected Void call() throws Exception {
                AuthApi.register(new RegisterRequest(login, password, lastName, firstName,
                        middleName, birthYear, phone));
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
            String msg = "Ошибка регистрации";

            if(ex instanceof ApiClient.ApiException apiEx) {
                if (apiEx.getStatusCode() == 400 || apiEx.getStatusCode() == 409) {
                    msg = "Такой логин уже занят или введены неверные данные";
                } else{
                    msg = "Ошибка сервера: " + apiEx.getBody();
                }
            }
            showError(msg);
        });

        new Thread(task).start();
    }

    @FXML
    private void onBack(){
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Подтверждение отмены регистрации");
        alert.setHeaderText("Вернуться на окно входа?");
        alert.showAndWait()
                .filter(response -> response == ButtonType.OK)
                .ifPresent(response -> openLoginWindow());
    }

    private void showError(String message) {errorLabel.setText(message);}

    private String parseStringOrNull(String s){
        return (s == null || s.isBlank()) ? null : s.trim();
        }


    private Integer parseIntOrNull(String s){
        if(s == null || s.isBlank()) return null;
        try{
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e)
        {
            return null;
        }
    }

    private void openMainScreen(){
        try {
            FXMLLoader loader = new FXMLLoader(
                    ClientApp.class.getResource("/com/library/client/fxml/main.fxml"));
            Parent root = loader.load();
            ClientApp.setScene(root, "Электронная библиотека — Каталог", 1100, 700, true);
        } catch (Exception e){
            e.printStackTrace();
            showError("Не удалось открыть главный экран: " + e.getMessage());
        }
    }

    private void openLoginWindow() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    ClientApp.class.getResource("/com/library/client/fxml/login.fxml"));
            Parent root = loader.load();
            ClientApp.setScene(root, "Электронная библиотека — Вход", 420, 420, true);
        } catch (Exception e){
            e.printStackTrace();
            showError("Не удалось открыть экран входа: " + e.getMessage());
        }
    }
}
