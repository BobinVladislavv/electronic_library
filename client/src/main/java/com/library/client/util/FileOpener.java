package com.library.client.util;

import com.library.client.ClientApp;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.FileChooser;

import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class FileOpener {

    public static String openFile(Path file){
        try{
            if(java.awt.Desktop.isDesktopSupported()){
                java.awt.Desktop desktop = java.awt.Desktop.getDesktop();
                if(desktop.isSupported(Desktop.Action.OPEN))
                {
                    desktop.open(file.toFile());
                    return "Файл открыт";
                }
            }
        } catch (Exception ex){
            ex.printStackTrace();
        }
        return askSaveAs(file);
    }

    private static String askSaveAs(Path source){
        String status = "";
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Сохранить файл книги");
        chooser.setInitialFileName(source.getFileName().toString());
        chooser.setInitialDirectory(source.getParent().toFile());

        File dest = chooser.showSaveDialog(ClientApp.getPrimaryStage());
        if(dest == null){
            return "Сохранение отменено";
        }

        try{
            Files.copy(source, dest.toPath(),
                    StandardCopyOption.REPLACE_EXISTING);
            status = "Файл сохранён: " + dest.getAbsolutePath();

            Alert alert = new Alert(Alert.AlertType.INFORMATION,
                    "Файл сохранён:\n" + dest.getAbsolutePath() +
                            "\n\nОткройте его вручную в любой программе для чтения.",
                    ButtonType.OK);
            alert.showAndWait();
        } catch (Exception ex){
            status = "Ошибка сохранения: " + ex.getMessage();
        }
        return status;
    }
}
