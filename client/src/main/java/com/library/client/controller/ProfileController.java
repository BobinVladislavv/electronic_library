package com.library.client.controller;

import com.library.client.ClientApp;
import com.library.client.api.ApiClient;
import com.library.client.util.Session;
import com.library.common.dto.UserProfileDto;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;

public class ProfileController {

    @FXML private Label loginLabel;
    @FXML private Label roleLabel;
    @FXML private Label nameLabel;
    @FXML private Label birthYearLabel;
    @FXML private Label phoneLabel;
    @FXML private Label createdLabel;
    @FXML private Label wishlistCountLabel;
    @FXML private Label ratingsCountLabel;
    @FXML private Label readCountLabel;
    @FXML private Label statusLabel;

    @FXML
    public void initialize() {
        statusLabel.setText("Загрузка профиля...");
        Task<UserProfileDto> task = new Task<>() {
            @Override
            protected UserProfileDto call() throws Exception {
                return ApiClient.get("/api/profile/me", UserProfileDto.class);
            }
        };
        task.setOnSucceeded(e -> {
            UserProfileDto p = task.getValue();
            loginLabel.setText(p.getLogin());
            roleLabel.setText(p.getRole());
            String name = (p.getLastName() != null ? p.getLastName() : "") +
                    (p.getFirstName() != null ? " " + p.getFirstName() : "") +
                    (p.getMiddleName() != null ? " " + p.getMiddleName() : "");
            nameLabel.setText(name.trim().isEmpty() ? "—" : name.trim());
            birthYearLabel.setText(p.getBirthYear() != null ? p.getBirthYear().toString() : "—");
            phoneLabel.setText(p.getPhone() != null ? p.getPhone() : "—");
            createdLabel.setText(p.getCreatedAt() != null ? p.getCreatedAt().toString() : "—");
            wishlistCountLabel.setText(String.valueOf(p.getWishlistCount() != null ? p.getWishlistCount() : 0));
            ratingsCountLabel.setText(String.valueOf(p.getRatingsCount() != null ? p.getRatingsCount() : 0));
            readCountLabel.setText(String.valueOf(p.getReadCount() != null ? p.getReadCount() : 0));
            statusLabel.setText("");
        });
        task.setOnFailed(e -> statusLabel.setText("Ошибка: " + task.getException().getMessage()));
        new Thread(task).start();
    }

    @FXML
    private void onBack() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    ClientApp.class.getResource("/com/library/client/fxml/main.fxml"));
            Parent root = loader.load();
            ClientApp.setScene(root, "Электронная библиотека — Каталог", 1100, 700, true);
        } catch (Exception e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR, "Не удалось вернуться: " + e.getMessage());
            alert.showAndWait();
        }
    }
}