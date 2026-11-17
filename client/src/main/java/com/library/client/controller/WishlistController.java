package com.library.client.controller;

import com.library.client.ClientApp;
import com.library.client.api.ApiClient;
import com.library.common.dto.WishlistItemDto;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.Arrays;
import java.util.List;

public class WishlistController {

    @FXML private Label statusLabel;
    @FXML private TableView<WishlistItemDto> wishlistTable;
    @FXML private TableColumn<WishlistItemDto, String> colTitle;
    @FXML private TableColumn<WishlistItemDto, String> colAuthor;
    @FXML private TableColumn<WishlistItemDto, String> colGenre;
    @FXML private TableColumn<WishlistItemDto, Integer> colYear;

    private final ObservableList<WishlistItemDto> items = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colTitle.setCellValueFactory(new PropertyValueFactory<>("editionTitle"));
        colAuthor.setCellValueFactory(new PropertyValueFactory<>("authorFullName"));
        colGenre.setCellValueFactory(new PropertyValueFactory<>("genreName"));
        colYear.setCellValueFactory(new PropertyValueFactory<>("publishYear"));

        wishlistTable.setItems(items);
        loadWishlist();
    }

    private void loadWishlist() {
        statusLabel.setText("Загрузка списка...");
        Task<List<WishlistItemDto>> task = new Task<>() {
            @Override
            protected List<WishlistItemDto> call() throws Exception {
                WishlistItemDto[] arr = ApiClient.get("/api/wishlist", WishlistItemDto[].class);
                return Arrays.asList(arr);
            }
        };
        task.setOnSucceeded(e -> {
            items.setAll(task.getValue());
            statusLabel.setText("В списке: " + items.size() + " книг");
        });
        task.setOnFailed(e -> statusLabel.setText("Ошибка: " + task.getException().getMessage()));
        new Thread(task).start();
    }

    @FXML
    private void onRemove() {
        WishlistItemDto selected = wishlistTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Выберите книгу для удаления");
            return;
        }
        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                ApiClient.delete("/api/wishlist/" + selected.getEditionId());
                return null;
            }
        };
        task.setOnSucceeded(e -> loadWishlist());
        task.setOnFailed(e -> showInfo("Ошибка: " + task.getException().getMessage()));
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
        }
    }

    private void showInfo(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}