package com.library.client.controller;

import com.library.client.ClientApp;
import com.library.client.api.ApiClient;
import com.library.client.api.FileApi;
import com.library.client.util.FileOpener;
import com.library.client.util.Session;
import com.library.common.dto.EditionDto;
import com.library.common.dto.GenreDto;
import com.library.common.dto.PageResponse;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;

import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class MainController {

    @FXML private Label userLabel;
    @FXML private TextField searchField;
    @FXML private ComboBox<GenreDto> genreCombo;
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

    @FXML private Button manageButton;
    @FXML private Button prevPageButton;
    @FXML private Button nextPageButton;
    @FXML private Label pageLabel;
    @FXML private TableColumn<EditionDto, Boolean> colRead;
    @FXML private CheckBox readCheckBox;

    private final ObservableList<EditionDto> books = FXCollections.observableArrayList();
    private int currentPage = 0;
    private int totalPages = 0;
    private static final int PAGE_SIZE = 20;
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

        colRead.setCellValueFactory(new PropertyValueFactory<>("read"));
        colTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        colAuthor.setCellValueFactory(new PropertyValueFactory<>("authorFullName"));
        colGenre.setCellValueFactory(new PropertyValueFactory<>("genreName"));
        colYear.setCellValueFactory(new PropertyValueFactory<>("publishYear"));
        colRating.setCellValueFactory(new PropertyValueFactory<>("averageRating"));
        colFormat.setCellValueFactory(new PropertyValueFactory<>("fileFormat"));

        // Кастомный рендер: показываем ✓ только если true, иначе пусто
        colRead.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || !item) {
                    setText("");
                } else {
                    setText("✓");
                    setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold; -fx-font-size: 16px;");
                }
            }
        });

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

        genreCombo.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(GenreDto item, boolean empty){
                super.updateItem(item, empty);
                setText(empty || item == null ? "Все жанры" : item.getName());
            }
        });
        genreCombo.setButtonCell(genreCombo.getCellFactory().call(null));
        loadGenres();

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

        // Синхронизация чекбокса при выборе строки в таблице
        booksTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                boolean isRead = Boolean.TRUE.equals(newSel.getRead());
                readCheckBox.setSelected(isRead);
                readCheckBox.setDisable(false);
            } else {
                readCheckBox.setSelected(false);
                readCheckBox.setDisable(true);
            }
        });
        readCheckBox.setDisable(true);

        loadBooks();
        updatePaginationControls();
    }

    @FXML
    private void onPrevPage()
    {
        if (currentPage >0)
        {
            currentPage--;
            applyFilters();
        }
    }
    @FXML
    private void onNextPage(){
        if(currentPage+1<totalPages){
            currentPage++;
            applyFilters();
        }
    }

    private void updatePaginationControls() {
        int displayCurrent = totalPages == 0 ? 0 : currentPage + 1;
        pageLabel.setText("Стр. "+displayCurrent+" из "+totalPages);
        prevPageButton.setDisable(currentPage<=0);
        nextPageButton.setDisable(currentPage+1>=totalPages);
    }

    private void loadBooks() {
        applyFilters();
    }

    @FXML
    private void onSearch() {
        currentPage=0;
        applyFilters();
    }

    @FXML
    private void onReset() {
        searchField.clear();
        yearFromField.clear();
        yearToField.clear();
        genreCombo.getSelectionModel().clearAndSelect(0);
        ratingCombo.getSelectionModel().selectFirst();
        currentPage=0;
        applyFilters();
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
        if(selected.getFileFormat() == null || selected.getFileFormat().isBlank())
        {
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

        Task<Path> task = new Task<Path>() {
            @Override
            protected Path call() throws Exception {
                return FileApi.downloadEdition(
                        selected.getId(),
                        selected.getTitle(),
                        selected.getFileFormat()
                );
            }
        };
        task.setOnSucceeded(e -> {
            Path file = task.getValue();
            statusLabel.setText("Файл скачан: " + file.getFileName());
            statusLabel.setText(FileOpener.openFile(file));
        });

        task.setOnFailed(e ->{
            Throwable ex = task.getException();
            String msg = ex != null ? ex.getMessage() : "Неизвестная ошибка";
            statusLabel.setText("Ошибка: " + msg);
            Alert alert = new Alert(Alert.AlertType.ERROR,
                    "Не удалось скачать файл:\n" + msg, ButtonType.OK);
            alert.showAndWait();
        });

        new Thread(task).start();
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

    @FXML
    private void onToggleRead(){
        EditionDto edition = booksTable.getSelectionModel().getSelectedItem();
        if (edition == null) {
            showInfo("Выберите книгу");
            return;
        }
        boolean newValue = readCheckBox.isSelected();
        Boolean currentValue = edition.getRead();

        if(currentValue != null && newValue == currentValue) return;

        readCheckBox.setDisable(true);
        statusLabel.setText(newValue ? "Отметка как прочитано..." : "Снятие отметки...");

        Task<Void> task = new Task<Void>() {
            @Override
            protected Void call() throws Exception {
                if(newValue)
                    ApiClient.post("/api/reading/"+edition.getId(), null, Void.class);
                else
                    ApiClient.delete("/api/reading/"+edition.getId());
                return null;
            }
        };

        task.setOnSucceeded(e ->{
            edition.setRead(newValue);
            booksTable.refresh();
            readCheckBox.setDisable(false);
            statusLabel.setText(newValue ? "Книга отмечена как прочитанная" : "Отметка снята");
        });

        task.setOnFailed(e -> {
            readCheckBox.setSelected(Boolean.TRUE.equals(currentValue));
            readCheckBox.setDisable(false);
            statusLabel.setText("Ошибка: " + task.getException().getMessage());
        });
        new Thread(task).start();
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

    private void loadGenres() {
        Task<GenreDto[]> task = new Task<>() {
            @Override
            protected GenreDto[] call() throws Exception {
                return ApiClient.get("/api/genres", GenreDto[].class);
            }
        };
        task.setOnSucceeded(e -> {
            genreCombo.getItems().clear();
            genreCombo.getItems().add(null);
            genreCombo.getItems().addAll(task.getValue());
            genreCombo.getSelectionModel().selectFirst();
        });
        task.setOnFailed(e->
                statusLabel.setText("Ошибка загрузки жанров"));
        new Thread(task).start();
    }
    private void applyFilters(){
        String url = buildFilterQuery();
        statusLabel.setText("Загрузка книг...");

        Task<PageResponse<EditionDto>> task = new Task<>() {
            @Override
            protected PageResponse<EditionDto> call() throws Exception {
                return ApiClient.getPage(url, EditionDto.class);
            }
        };


        task.setOnSucceeded(e -> {
            PageResponse<EditionDto> page = task.getValue();
            books.setAll(page.content());

            totalPages=page.totalPages();
            currentPage=page.number();

            statusLabel.setText("Найдено книг: " + page.totalElements());
            updatePaginationControls();
        });

        task.setOnFailed(e -> {
            Throwable ex = task.getException();
            statusLabel.setText("Ошибка загрузки: " + (ex != null ? ex.getMessage() : "?"));
            if (ex != null) ex.printStackTrace();
        });
        new Thread(task).start();
    }

    private String buildFilterQuery(){
        StringBuilder sb = new StringBuilder("/api/editions");
        sb.append("?page=").append(currentPage);
        sb.append("&size=").append(PAGE_SIZE);
        sb.append("&sortBy=id&direction=desc");

        String search = searchField.getText().trim();
        if(!search.isEmpty()){
            sb.append("&search=").append(urlEncode(search));
        }

        GenreDto genre = genreCombo.getValue();
        if(genre != null)
            sb.append("&genreId=").append(genre.getId());


        Integer yf = parseIntOrNull(yearFromField.getText());
        if(yf != null)
            sb.append("&yearFrom=").append(yf);

        Integer yt = parseIntOrNull(yearToField.getText());
        if(yt != null)
            sb.append("&yearTo=").append(yt);

        Double minRating =parseMinRating(ratingCombo.getValue());
        if(minRating != null)
            sb.append("&minRating=").append(minRating);

        return sb.toString();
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

    private Double parseMinRating(String s){
        if (s == null || s.equals("Не важно")) return null;
        if(s.startsWith("от ")){
            try{
                return Double.parseDouble(s.substring(3).trim());
            } catch (NumberFormatException e){
                return null;
            }
        }
        return null;
    }
}