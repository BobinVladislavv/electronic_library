package com.library.client.controller;

import com.library.client.ClientApp;
import com.library.client.api.ApiClient;
import com.library.client.util.Session;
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

public class MainController {

    @FXML private Label userLabel;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> genreCombo;
    @FXML private TextField yearFromField;
    @FXML private TextField yearToField;
    @FXML private ComboBox<String> ratingCombo;
    @FXML private Label statusLabel;
    @FXML private TableView<EditionDto> booksTable;
    @FXML private TableColumn<EditionDto, String> colTitle;
    @FXML private TableColumn<EditionDto, String> colAuthor;
    @FXML private TableColumn<EditionDto, String> colGenre;
    @FXML private TableColumn<EditionDto, Integer> colYear;
    @FXML private TableColumn<EditionDto, Double> colRating;
    @FXML private TableColumn<EditionDto, String> colFormat;

    private final ObservableList<EditionDto> books = FXCollections.observableArrayList();
    @FXML private Button manageButton;

    @FXML
    private void onManage() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    ClientApp.class.getResource("/com/library/client/fxml/admin-panel.fxml"));
            Parent root = loader.load();
            ClientApp.setScene(root, "Управление каталогом", 1200, 750, true);
        } catch (Exception e) {
            e.printStackTrace();
            showInfo("Ошибка открытия панели: " + e.getMessage());
        }
    }

    @FXML
    public void initialize() {
        userLabel.setText(Session.getLogin() + " (" + Session.getRole() + ")");

        manageButton.setVisible(Session.canManageCatalog());
        manageButton.setManaged(Session.canManageCatalog());

        colTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        colAuthor.setCellValueFactory(new PropertyValueFactory<>("authorFullName"));
        colGenre.setCellValueFactory(new PropertyValueFactory<>("genreName"));
        colYear.setCellValueFactory(new PropertyValueFactory<>("publishYear"));
        colRating.setCellValueFactory(new PropertyValueFactory<>("averageRating"));
        colFormat.setCellValueFactory(new PropertyValueFactory<>("fileFormat"));

        // Красивый рендер рейтинга со звёздами
        colRating.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || item == 0.0) {
                    setText("");
                } else {
                    setText(String.format("%.1f ★", item));
                }
            }
        });

        genreCombo.getItems().add("Все жанры");
        genreCombo.getSelectionModel().selectFirst();

        ratingCombo.getItems().addAll("Не важно", "от 3", "от 4", "от 4.5");
        ratingCombo.getSelectionModel().selectFirst();

        booksTable.setItems(books);

        // Двойной клик открывает карточку книги
        booksTable.setRowFactory(tv -> {
            TableRow<EditionDto> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    onOpenBook();
                }
            });
            return row;
        });

        loadBooks();
    }

    private void loadBooks() {
        statusLabel.setText("Загрузка книг...");

        // Пока фильтры не применяем — берём все книги с сервера
        Task<PageResponse<EditionDto>> task = new Task<>() {
            @Override
            protected PageResponse<EditionDto> call() throws Exception {
                return ApiClient.getPage("/api/editions?size=50", EditionDto.class);
            }
        };


        task.setOnSucceeded(e -> {
            PageResponse<EditionDto> page = task.getValue();
            books.setAll(page.content());
            statusLabel.setText("Найдено книг: " + page.totalElements() +
                    " (страница "+(page.number()+1) + " из "+ page.totalPages()+")");
        });

        task.setOnFailed(e -> {
            Throwable ex = task.getException();
            statusLabel.setText("Ошибка загрузки: " + (ex != null ? ex.getMessage() : "?"));
            if (ex != null) ex.printStackTrace();
        });

        new Thread(task).start();
    }

    @FXML
    private void onSearch() {
        // Простая локальная фильтрация (серверный поиск — позже)
        String query = searchField.getText().trim();
        String path = query.isEmpty()
                ? "/api/editions?size=50"
                : "/api/editions?size=50&search="+urlEncode(query);

        Task<PageResponse<EditionDto>> task = new Task<>() {
            @Override
            protected PageResponse<EditionDto> call() throws Exception {
                return ApiClient.getPage(path, EditionDto.class);
            }
        };
        task.setOnSucceeded(e -> {
            PageResponse<EditionDto> page = task.getValue();
            books.setAll(page.content());
            statusLabel.setText("Найдено книг: " + page.totalElements());
        });

        task.setOnFailed(e -> statusLabel.setText("Ошибка: " + task.getException().getMessage()));
        new Thread(task).start();
    }

    @FXML
    private void onReset() {
        searchField.clear();
        yearFromField.clear();
        yearToField.clear();
        genreCombo.getSelectionModel().selectFirst();
        ratingCombo.getSelectionModel().selectFirst();
        loadBooks();
    }

    @FXML
    private void onOpenBook() {
        EditionDto selected = booksTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Выберите книгу в таблице");
            return;
        }
        openBookCard(selected);
    }
    private void openBookCard(EditionDto edition) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    ClientApp.class.getResource("/com/library/client/fxml/book-card.fxml"));
            Parent root = loader.load();
            BookCardController controller = loader.getController();
            controller.setEdition(edition);
            ClientApp.setScene(root, "Карточка книги", 900, 650, true);
        } catch (Exception e) {
            e.printStackTrace();
            showInfo("Ошибка открытия карточки: " + e.getMessage());
        }
    }

    @FXML
    private void onAddToWishlist() {
        EditionDto selected = booksTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Выберите книгу");
            return;
        }
        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                ApiClient.post("/api/wishlist/" + selected.getId(), null, Void.class);
                return null;
            }
        };
        task.setOnSucceeded(e -> showInfo("Книга добавлена в список желаемого"));
        task.setOnFailed(e -> {
            String msg = task.getException().getMessage();
            if (msg != null && msg.contains("уже в списке")) {
                showInfo("Эта книга уже в списке желаемого");
            } else {
                showInfo("Ошибка: " + msg);
            }
        });
        new Thread(task).start();
    }

    @FXML
    private void onRead() {
        EditionDto selected = booksTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Выберите книгу");
            return;
        }
        String url = ApiClient.BASE_URL + "/api/editions/" + selected.getId() + "/download";
        showInfo("Файл книги доступен по адресу:\n" + url +
                "\n\nСкачивание через клиент будет добавлено позже.");
    }

    @FXML
    private void onProfile() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    ClientApp.class.getResource("/com/library/client/fxml/profile.fxml"));
            Parent root = loader.load();
            ClientApp.setScene(root, "Мой профиль", 600, 500, false);
        } catch (Exception e) {
            e.printStackTrace();
            showInfo("Ошибка открытия профиля: " + e.getMessage());
        }
    }

    @FXML
    private void onWishlist() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    ClientApp.class.getResource("/com/library/client/fxml/wishlist.fxml"));
            Parent root = loader.load();
            ClientApp.setScene(root, "Мой список желаемого", 900, 600, true);
        } catch (Exception e) {
            e.printStackTrace();
            showInfo("Ошибка открытия списка: " + e.getMessage());
        }
    }

    @FXML
    private void onLogout() {
        Session.clear();
        try {
            FXMLLoader loader = new FXMLLoader(
                    ClientApp.class.getResource("/com/library/client/fxml/login.fxml"));
            Parent root = loader.load();
            ClientApp.setScene(root, "Электронная библиотека — Вход", 420, 420, false);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showInfo(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    private String nvl(Object o) {
        return o == null ? "—" : o.toString();
    }

    private static String urlEncode(String s) {
        return java.net.URLEncoder.encode(s, java.nio.charset.StandardCharsets.UTF_8);
    }
}