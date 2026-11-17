package com.library.client.controller;

import com.library.client.ClientApp;
import com.library.client.api.ApiClient;
import com.library.client.api.FileApi;
import com.library.client.util.Session;
import com.library.common.dto.EditionDto;
import com.library.common.dto.RatingDto;
import com.library.common.dto.RatingRequest;
import com.library.common.dto.RatingStatsDto;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;

import java.io.ByteArrayInputStream;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;

public class BookCardController {

    @FXML private ImageView coverImage;
    @FXML private Label titleLabel;
    @FXML private Label authorLabel;
    @FXML private Label genreLabel;
    @FXML private Label yearLabel;
    @FXML private Label publisherLabel;
    @FXML private Label pagesLabel;
    @FXML private Label isbnLabel;
    @FXML private Label formatLabel;
    @FXML private TextArea descriptionArea;

    @FXML private HBox starsBox;
    @FXML private Label averageRatingLabel;
    @FXML private Label ratingCountLabel;
    @FXML private Label myRatingLabel;

    @FXML private Button readButton;
    @FXML private Button wishlistButton;
    @FXML private Button closeButton;
    @FXML private Label statusLabel;

    private EditionDto edition;
    private Short myRating;

    /** Вызывается из MainController после загрузки FXML */
    public void setEdition(EditionDto edition) {
        this.edition = edition;
        renderEdition();
        loadRatingStats();
        loadCover();
    }

    private void renderEdition() {
        titleLabel.setText(nvl(edition.getTitle()));
        authorLabel.setText(nvl(edition.getAuthorFullName()));
        genreLabel.setText(nvl(edition.getGenreName()));
        yearLabel.setText(edition.getPublishYear() != null ? edition.getPublishYear().toString() : "—");
        publisherLabel.setText(nvl(edition.getPublisher()));
        pagesLabel.setText(edition.getPages() != null ? edition.getPages().toString() : "—");
        isbnLabel.setText(nvl(edition.getIsbn()));
        formatLabel.setText(nvl(edition.getFileFormat()));
        descriptionArea.setText(nvl(edition.getDescription()));

        updateStars(0);
    }

    private void loadCover() {
        Task<Image> task = new Task<>() {
            @Override
            protected Image call() {
                try {
                    String url = ApiClient.BASE_URL + "/api/editions/" + edition.getId() + "/cover";
                    HttpClient client = HttpClient.newHttpClient();
                    HttpRequest req = HttpRequest.newBuilder()
                            .uri(java.net.URI.create(url))
                            .GET().build();
                    HttpResponse<byte[]> resp = client.send(req, HttpResponse.BodyHandlers.ofByteArray());
                    if (resp.statusCode() == 200 && resp.body().length > 0) {
                        return new Image(new ByteArrayInputStream(resp.body()));
                    }
                } catch (Exception ignored) {}
                return null;
            }
        };
        task.setOnSucceeded(e -> {
            Image img = task.getValue();
            if (img != null) {
                coverImage.setImage(img);
            }
        });
        new Thread(task).start();
    }

    private void loadRatingStats() {
        Task<RatingStatsDto> task = new Task<>() {
            @Override
            protected RatingStatsDto call() throws Exception {
                return ApiClient.get(
                        "/api/ratings/edition/" + edition.getId() + "/average",
                        RatingStatsDto.class);
            }
        };
        task.setOnSucceeded(e -> {
            RatingStatsDto stats = task.getValue();
            double avg = stats.getAverageRating() != null ? stats.getAverageRating() : 0.0;
            long count = stats.getRatingCount() != null ? stats.getRatingCount() : 0;
            averageRatingLabel.setText(String.format("%.1f", avg));
            ratingCountLabel.setText("(" + count + " " + wordRatings(count) + ")");

            myRating = stats.getMyRating();
            if (myRating != null) {
                myRatingLabel.setText("Ваша оценка: " + myRating + " ★");
                updateStars(myRating);
            } else {
                myRatingLabel.setText("Вы ещё не оценили");
                updateStars(0);
            }
        });
        task.setOnFailed(e -> {
            averageRatingLabel.setText("—");
            ratingCountLabel.setText("");
        });
        new Thread(task).start();
    }

    private String wordRatings(long n) {
        long mod10 = n % 10;
        long mod100 = n % 100;
        if (mod10 == 1 && mod100 != 11) return "оценка";
        if (mod10 >= 2 && mod10 <= 4 && (mod100 < 10 || mod100 >= 20)) return "оценки";
        return "оценок";
    }

    /** Обновляет отображение звёзд в starsBox */
    private void updateStars(int score) {
        starsBox.getChildren().clear();
        for (int i = 1; i <= 5; i++) {
            Label star = new Label(i <= score ? "★" : "☆");
            star.getStyleClass().add("star");
            final int value = i;
            star.setOnMouseClicked(e -> rate(value));
            star.setOnMouseEntered(e -> previewStars(value));
            starsBox.getChildren().add(star);
        }
        starsBox.setOnMouseExited(e -> updateStars(myRating != null ? myRating : 0));
    }

    private void previewStars(int score) {
        int idx = 0;
        for (var node : starsBox.getChildren()) {
            idx++;
            Label star = (Label) node;
            star.setText(idx <= score ? "★" : "☆");
        }
    }

    private void rate(int score) {
        if (edition == null) return;
        statusLabel.setText("Отправка оценки...");

        Task<RatingDto> task = new Task<>() {
            @Override
            protected RatingDto call() throws Exception {
                RatingRequest req = new RatingRequest((short) score, null);
                return ApiClient.post(
                        "/api/ratings/" + edition.getId(),
                        req,
                        RatingDto.class);
            }
        };
        task.setOnSucceeded(e -> {
            myRating = (short) score;
            statusLabel.setText("Оценка сохранена!");
            myRatingLabel.setText("Ваша оценка: " + score + " ★");
            updateStars(score);
            // Обновим средний рейтинг
            loadRatingStats();
        });
        task.setOnFailed(e -> {
            Throwable ex = task.getException();
            statusLabel.setText("Ошибка: " + (ex != null ? ex.getMessage() : "?"));
        });
        new Thread(task).start();
    }

    @FXML
    private void onRead() {
        if (edition == null) return;

        // Проверка: есть ли у книги файл
        if (edition.getFileFormat() == null || edition.getFileFormat().isBlank()) {
            statusLabel.setText("Для этой книги не загружен файл");
            Alert alert = new Alert(Alert.AlertType.WARNING,
                    "Файл книги не загружен на сервер.\n" +
                    "Обратитесь к администратору или загрузите файл через Swagger UI.",
                    ButtonType.OK);
            alert.setHeaderText("Файл недоступен");
            alert.showAndWait();
            return;
        }

        statusLabel.setText("Скачивание файла...");

        Task<Path> task = new Task<>() {
            @Override
            protected Path call() throws Exception {
                return FileApi.downloadEdition(
                        edition.getId(),
                        edition.getTitle(),
                        edition.getFileFormat());
            }
        };

        task.setOnSucceeded(e -> {
            Path file = task.getValue();
            statusLabel.setText("Файл скачан: " + file.getFileName());
            openFile(file);
        });

        task.setOnFailed(e -> {
            Throwable ex = task.getException();
            String msg = ex != null ? ex.getMessage() : "Неизвестная ошибка";
            statusLabel.setText("Ошибка: " + msg);
            Alert alert = new Alert(Alert.AlertType.ERROR,
                    "Не удалось скачать файл:\n" + msg, ButtonType.OK);
            alert.showAndWait();
        });

        new Thread(task).start();
    }

    /**
     * Открывает файл системной программой.
     * Если не удалось — предлагает сохранить в выбранную папку.
     */
    private void openFile(Path file) {
        // Сначала пробуем Desktop.open() — откроет в системном просмотрщике PDF
        try {
            if (java.awt.Desktop.isDesktopSupported()) {
                java.awt.Desktop desktop = java.awt.Desktop.getDesktop();
                if (desktop.isSupported(java.awt.Desktop.Action.OPEN)) {
                    desktop.open(file.toFile());
                    return;
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        // Если Desktop не сработал — предлагаем сохранить файл вручную
        askSaveAs(file);
    }

    /**
     * Диалог «Сохранить как» — если не удалось открыть файл напрямую.
     */
    private void askSaveAs(Path source) {
        javafx.stage.FileChooser chooser = new javafx.stage.FileChooser();
        chooser.setTitle("Сохранить файл книги");
        chooser.setInitialFileName(source.getFileName().toString());
        chooser.setInitialDirectory(source.getParent().toFile());

        java.io.File dest = chooser.showSaveDialog(ClientApp.getPrimaryStage());
        if (dest == null) {
            statusLabel.setText("Сохранение отменено");
            return;
        }

        try {
            java.nio.file.Files.copy(source, dest.toPath(),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            statusLabel.setText("Файл сохранён: " + dest.getAbsolutePath());

            Alert alert = new Alert(Alert.AlertType.INFORMATION,
                    "Файл сохранён:\n" + dest.getAbsolutePath() +
                    "\n\nОткройте его вручную в любой программе для чтения.",
                    ButtonType.OK);
            alert.showAndWait();
        } catch (Exception ex) {
            statusLabel.setText("Ошибка сохранения: " + ex.getMessage());
        }
    }

    @FXML
    private void onAddToWishlist() {
        if (edition == null) return;
        statusLabel.setText("Добавление в список...");
        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                ApiClient.post("/api/wishlist/" + edition.getId(), null, Void.class);
                return null;
            }
        };
        task.setOnSucceeded(e -> statusLabel.setText("Добавлено в список желаемого!"));
        task.setOnFailed(e -> {
            String msg = task.getException().getMessage();
            if (msg != null && msg.contains("уже в списке")) {
                statusLabel.setText("Эта книга уже в списке желаемого");
            } else {
                statusLabel.setText("Ошибка: " + msg);
            }
        });
        new Thread(task).start();
    }

    @FXML
    private void onClose() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    ClientApp.class.getResource("/com/library/client/fxml/main.fxml"));
            Parent root = loader.load();
            ClientApp.setScene(root, "Электронная библиотека — Каталог", 1100, 700, true);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String nvl(Object o) {
        return o == null ? "—" : o.toString();
    }
}