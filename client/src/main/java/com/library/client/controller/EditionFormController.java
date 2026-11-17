package com.library.client.controller;

import com.library.client.ClientApp;
import com.library.client.api.ApiClient;
import com.library.client.util.Session;
import com.library.common.dto.*;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.*;

import java.io.File;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.util.List;

public class EditionFormController {

    @FXML private Label headerLabel;

    // Автор
    @FXML private TextField authorLastNameField;
    @FXML private TextField authorFirstNameField;
    @FXML private TextField authorMiddleNameField;
    @FXML private TextField authorBirthYearField;

    // Произведение
    @FXML private TextField workTitleField;
    @FXML private ComboBox<GenreDto> genreCombo;
    @FXML private TextField writtenYearField;
    @FXML private TextArea descriptionArea;

    // Издание
    @FXML private TextField editionTitleField;
    @FXML private TextField publisherField;
    @FXML private TextField publishYearField;
    @FXML private TextField isbnField;
    @FXML private TextField pagesField;

    // Файлы
    @FXML private Label formatLabel;
    @FXML private Label fileSizeLabel;
    @FXML private Label coverStatusLabel;
    @FXML private Label statusLabel;

    @FXML private Button saveButton;

    private EditionDto edition;              // null = создание новой книги
    private Runnable onSaved;
    private File pendingFile;
    private File pendingCover;

    public void setEdition(EditionDto edition) {
        this.edition = edition;
        if (edition == null) {
            headerLabel.setText("Новая книга");
        } else {
            headerLabel.setText("Просмотр: " + edition.getTitle());
            fillFromEdition(edition);
            // В режиме просмотра — только чтение (можно расширить позже)
            //disableEverything();
        }
        loadGenres();
    }

    public void setOnSaved(Runnable callback) {
        this.onSaved = callback;
    }

    private void fillFromEdition(EditionDto e) {
        editionTitleField.setText(e.getTitle());
        publisherField.setText(e.getPublisher());
        publishYearField.setText(e.getPublishYear() != null ? e.getPublishYear().toString() : "");
        isbnField.setText(e.getIsbn());
        pagesField.setText(e.getPages() != null ? e.getPages().toString() : "");
        formatLabel.setText(e.getFileFormat() != null ? e.getFileFormat() : "—");
        fileSizeLabel.setText(e.getFileSize() != null ? formatSize(e.getFileSize()) : "—");
        workTitleField.setText(e.getWorkTitle());
        descriptionArea.setText(e.getDescription());

        // ФИО автора разбираем по частям
        String fullName = e.getAuthorFullName();
        if (fullName != null) {
            String[] parts = fullName.split("\\s+");
            if (parts.length > 0) authorLastNameField.setText(parts[0]);
            if (parts.length > 1) authorFirstNameField.setText(parts[1]);
            if (parts.length > 2) authorMiddleNameField.setText(parts[2]);
        }
    }

    private void disableEverything() {
        authorLastNameField.setDisable(true);
        authorFirstNameField.setDisable(true);
        authorMiddleNameField.setDisable(true);
        authorBirthYearField.setDisable(true);
        workTitleField.setDisable(true);
        genreCombo.setDisable(true);
        writtenYearField.setDisable(true);
        descriptionArea.setDisable(true);
        editionTitleField.setDisable(true);
        publisherField.setDisable(true);
        publishYearField.setDisable(true);
        isbnField.setDisable(true);
        pagesField.setDisable(true);
        saveButton.setDisable(true);
    }

    private void loadGenres() {
        Task<List<GenreDto>> task = new Task<>() {
            @Override
            protected List<GenreDto> call() throws Exception {
                GenreDto[] arr = ApiClient.get("/api/genres", GenreDto[].class);
                return java.util.Arrays.asList(arr);
            }
        };
        task.setOnSucceeded(ev -> {
            genreCombo.setItems(FXCollections.observableArrayList(task.getValue()));
            genreCombo.setCellFactory(lv -> new ListCell<>() {
                @Override
                protected void updateItem(GenreDto item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? "" : item.getName());
                }
            });
            genreCombo.setButtonCell(genreCombo.getCellFactory().call(null));
        });
        new Thread(task).start();
    }

    @FXML
    private void onPickFile() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Выберите файл книги");
        chooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("PDF", "*.pdf"),
                new FileChooser.ExtensionFilter("EPUB", "*.epub"),
                new FileChooser.ExtensionFilter("TXT", "*.txt"),
                new FileChooser.ExtensionFilter("Все файлы", "*.*")
        );
        File f = chooser.showOpenDialog(ClientApp.getPrimaryStage());
        if (f != null) {
            pendingFile = f;
            formatLabel.setText(ext(f.getName()).toUpperCase());
            fileSizeLabel.setText(formatSize(f.length()));
            statusLabel.setText("Файл выбран: " + f.getName());
        }
    }

    @FXML
    private void onPickCover() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Выберите обложку");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Изображения", "*.jpg", "*.jpeg", "*.png", "*.webp")
        );
        File f = chooser.showOpenDialog(ClientApp.getPrimaryStage());
        if (f != null) {
            pendingCover = f;
            coverStatusLabel.setText("Обложка: " + f.getName());
        }
    }

    @FXML
    private void onSave() {
        // Валидация
        if (authorLastNameField.getText().isBlank()) {
            showError("Введите фамилию автора");
            return;
        }
        if (authorFirstNameField.getText().isBlank()) {
            showError("Введите имя автора");
            return;
        }
        if (workTitleField.getText().isBlank()) {
            showError("Введите название произведения");
            return;
        }
        if (editionTitleField.getText().isBlank()) {
            showError("Введите название издания");
            return;
        }

        statusLabel.setText("Сохранение...");
        saveButton.setDisable(true);

        final boolean isCreate = (edition == null);   // ← ключевое

        Task<EditionDto> task = new Task<>() {
            @Override
            protected EditionDto call() throws Exception {
                CreateEditionFullDto dto = new CreateEditionFullDto();
                dto.setAuthorLastName(authorLastNameField.getText().trim());
                dto.setAuthorFirstName(authorFirstNameField.getText().trim());
                dto.setAuthorMiddleName(blankToNull(authorMiddleNameField.getText()));
                dto.setAuthorBirthYear(parseInt(authorBirthYearField.getText()));

                dto.setWorkTitle(workTitleField.getText().trim());
                if (genreCombo.getValue() != null) {
                    dto.setGenreId(genreCombo.getValue().getId());
                }
                dto.setWrittenYear(parseInt(writtenYearField.getText()));
                dto.setDescription(blankToNull(descriptionArea.getText()));

                dto.setEditionTitle(editionTitleField.getText().trim());
                dto.setPublisher(blankToNull(publisherField.getText()));
                dto.setPublishYear(parseInt(publishYearField.getText()));
                dto.setIsbn(blankToNull(isbnField.getText()));
                dto.setPages(parseInt(pagesField.getText()));

                EditionDto result;
                if (isCreate) {
                    // СОЗДАНИЕ — POST /api/editions/full
                    result = ApiClient.post("/api/editions/full", dto, EditionDto.class);
                } else {
                    // РЕДАКТИРОВАНИЕ — PUT /api/editions/{id}/full
                    result = ApiClient.put("/api/editions/" + edition.getId() + "/full",
                            dto, EditionDto.class);
                }

                // Файлы — только если выбраны новые
                if (pendingFile != null) {
                    uploadFile(result.getId(), pendingFile, false);
                }
                if (pendingCover != null) {
                    uploadFile(result.getId(), pendingCover, true);
                }
                return result;
            }
        };

        task.setOnSucceeded(e -> {
            statusLabel.setText("Сохранено");
            saveButton.setDisable(false);
            if (onSaved != null) onSaved.run();
            backToList();
        });
        task.setOnFailed(e -> {
            saveButton.setDisable(false);
            Throwable ex = task.getException();
            statusLabel.setText("Ошибка: " + ex.getMessage());
            showError(ex.getMessage());
        });
        new Thread(task).start();
    }

    private void uploadFile(Long editionId, File file, boolean isCover) throws Exception {
        String endpoint = isCover
                ? ApiClient.BASE_URL + "/api/editions/" + editionId + "/cover"
                : ApiClient.BASE_URL + "/api/editions/" + editionId + "/upload";

        // Определяем MIME по расширению файла
        String mime = guessContentType(file.getName());
        MediaType mediaType = MediaType.parse(mime);

        System.out.println(">>> Upload: " + file.getName() + " (" + file.length() + " bytes), MIME=" + mime);

        RequestBody fileBody = RequestBody.create(file, mediaType);

        MultipartBody body = new MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("file", file.getName(), fileBody)
                .build();

        System.out.println(">>> Body Content-Type: " + body.contentType());
        System.out.println(">>> Body Content-Length: " + body.contentLength());

        Request request = new Request.Builder()
                .url(endpoint)
                .header("Authorization", Session.getBearerHeader())
                .post(body)
                .build();

        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(java.time.Duration.ofSeconds(30))
                .writeTimeout(java.time.Duration.ofSeconds(120))
                .readTimeout(java.time.Duration.ofSeconds(120))
                .build();

        try (Response response = client.newCall(request).execute()) {
            String bodyStr = response.body() != null ? response.body().string() : "";
            System.out.println(">>> Response: " + response.code() + " " + bodyStr);

            if (!response.isSuccessful()) {
                throw new RuntimeException("HTTP " + response.code() + ": " + bodyStr);
            }
        }
    }

    /** Определяем Content-Type по расширению */
    private String guessContentType(String filename) {
        String lower = filename.toLowerCase();
        if (lower.endsWith(".pdf"))  return "application/pdf";
        if (lower.endsWith(".epub")) return "application/epub+zip";
        if (lower.endsWith(".txt"))  return "text/plain";
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
        if (lower.endsWith(".png"))  return "image/png";
        if (lower.endsWith(".webp")) return "image/webp";
        return "application/octet-stream";
    }

    @FXML
    private void onCancel() {
        backToList();
    }

    private void backToList() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    ClientApp.class.getResource("/com/library/client/fxml/admin-panel.fxml"));
            Parent root = loader.load();
            ClientApp.setScene(root, "Управление каталогом", 1200, 750, true);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Integer parseInt(String s) {
        if (s == null || s.isBlank()) return null;
        try { return Integer.parseInt(s.trim()); } catch (NumberFormatException e) { return null; }
    }

    private String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }

    private String ext(String name) {
        int dot = name.lastIndexOf('.');
        return dot >= 0 ? name.substring(dot + 1) : "";
    }

    private String formatSize(long bytes) {
        if (bytes < 1024) return bytes + " Б";
        if (bytes < 1024 * 1024) return String.format("%.1f КБ", bytes / 1024.0);
        return String.format("%.1f МБ", bytes / (1024.0 * 1024));
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        alert.setHeaderText("Ошибка");
        alert.showAndWait();
    }
}