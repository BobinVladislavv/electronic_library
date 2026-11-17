package com.library.client;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class ClientApp extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws IOException {
        primaryStage = stage;

        FXMLLoader loader = new FXMLLoader(
                ClientApp.class.getResource("/com/library/client/fxml/login.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root, 420, 420);
        applyStylesheet(scene);

        stage.setTitle("Электронная библиотека — Вход");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    /** Переключить сцену (используется контроллерами) */
    public static void setScene(Parent root, String title, double width, double height, boolean resizable) {
        Scene scene = new Scene(root, width, height);
        applyStylesheet(scene);
        primaryStage.setTitle(title);
        primaryStage.setScene(scene);
        primaryStage.setWidth(width);
        primaryStage.setHeight(height);
        primaryStage.setResizable(resizable);
    }

    private static void applyStylesheet(Scene scene) {
        var css = ClientApp.class.getResource("/com/library/client/css/style.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static void main(String[] args) {
        launch(args);
    }
}