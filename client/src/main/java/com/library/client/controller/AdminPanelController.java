package com.library.client.controller;

import com.library.client.ClientApp;
import com.library.client.api.ApiClient;
import com.library.common.dto.EditionDto;
import com.library.common.dto.PageResponse;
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

public class AdminPanelController {

    @FXML private Label statusLabel;
    @FXML private TableView<EditionDto> editionsTable;
    @FXML private TableColumn<EditionDto, Long> colId;
    @FXML private TableColumn<EditionDto, String> colTitle;
    @FXML private TableColumn<EditionDto, String> colAuthor;
    @FXML private TableColumn<EditionDto, String> colGenre;
    @FXML private TableColumn<EditionDto, Integer> colYear;
    @FXML private TableColumn<EditionDto, String> colFormat;
    @FXML private TableColumn<EditionDto, Long> colFileSize;

    private final ObservableList<EditionDto> editions = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        colAuthor.setCellValueFactory(new PropertyValueFactory<>("authorFullName"));
        colGenre.setCellValueFactory(new PropertyValueFactory<>("genreName"));
        colYear.setCellValueFactory(new PropertyValueFactory<>("publishYear"));
        colFormat.setCellValueFactory(new PropertyValueFactory<>("fileFormat"));
        colFileSize.setCellValueFactory(new PropertyValueFactory<>("fileSize"));

        colFileSize.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Long size, boolean empty) {
                super.updateItem(size, empty);
                if (empty || size == null) setText("");
                else setText(formatSize(size));
            }
        });

        editionsTable.setItems(editions);

        editionsTable.setRowFactory(tv -> {
            TableRow<EditionDto> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    openEditionForm(row.getItem());
                }
            });
            return row;
        });

        loadEditions();
    }

    private void loadEditions() {
        statusLabel.setText("Загрузка...");
        Task<PageResponse<EditionDto>> task = new Task<>() {
            @Override
            protected PageResponse<EditionDto> call() throws Exception {
                return ApiClient.getPage("/api/editions?size=200&sortBy=id&direction=desc", EditionDto.class);
            }
        };

        task.setOnSucceeded(e -> {
            PageResponse<EditionDto> page = task.getValue();
            editions.setAll(page.content());
            statusLabel.setText("Всего изданий: " + page.totalElements());
        });
        task.setOnFailed(e -> statusLabel.setText(extractErrorMessage(task.getException())));
        new Thread(task).start();
    }

    @FXML
    private void onAdd() {
        openEditionForm(null);
    }

    @FXML
    private void onEdit() {
        EditionDto selected = editionsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Выберите издание");
            return;
        }
        openEditionForm(selected);
    }

    @FXML
    private void onDelete() {
        EditionDto selected = editionsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Выберите издание");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Удалить издание \"" + selected.getTitle() + "\"?\n" +
                "Файл книги тоже будет удалён.",
                ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText("Подтверждение удаления");
        if (confirm.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
            return;
        }

        statusLabel.setText("Удаление...");
        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                ApiClient.delete("/api/editions/" + selected.getId());
                return null;
            }
        };
        task.setOnSucceeded(e -> {
            statusLabel.setText("Издание удалено");
            loadEditions();
        });
        task.setOnFailed(e -> {
            statusLabel.setText("Ошибка удаления");
            showInfo(extractErrorMessage(task.getException()));
        });
        new Thread(task).start();
    }

    @FXML
    private void onRefresh() {
        loadEditions();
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

    private void openEditionForm(EditionDto edition) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    ClientApp.class.getResource("/com/library/client/fxml/edition-form.fxml"));
            Parent root = loader.load();
            EditionFormController controller = loader.getController();
            controller.setEdition(edition);
            controller.setOnSaved(this::loadEditions);
            ClientApp.setScene(root, edition == null ? "Новое издание" : "Редактирование издания",
                    700, 700, false);
        } catch (Exception e) {
            e.printStackTrace();
            showInfo("Ошибка открытия формы: " + e.getMessage());
        }
    }

    private String formatSize(Long bytes) {
        if (bytes == null) return "";
        if (bytes < 1024) return bytes + " Б";
        if (bytes < 1024 * 1024) return String.format("%.1f КБ", bytes / 1024.0);
        return String.format("%.1f МБ", bytes / (1024.0 * 1024));
    }

    private void showInfo(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    private String extractErrorMessage(Throwable ex) {
        if (ex instanceof ApiClient.ApiException apiEx) {
            return "Ошибка сервера (" + apiEx.getStatusCode() + ")";
        }
        return ex != null ? ex.getMessage() : "Неизвестная ошибка";
    }
}