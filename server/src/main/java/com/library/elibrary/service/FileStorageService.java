package com.library.elibrary.service;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@Service
@Slf4j
public class FileStorageService {

    @Value("${app.files.books-dir}")
    private String booksDir;

    @Value("${app.files.covers-dir}")
    private String coversDir;

    private Path booksPath;
    private Path coversPath;

    @PostConstruct
    public void init() throws IOException {
        booksPath = Paths.get(booksDir).toAbsolutePath().normalize();
        coversPath = Paths.get(coversDir).toAbsolutePath().normalize();
        Files.createDirectories(booksPath);
        Files.createDirectories(coversPath);
        log.info("Books dir: {}", booksPath);
        log.info("Covers dir: {}", coversPath);
    }

    /**
     * Сохраняет файл книги. Возвращает относительный путь (для сохранения в БД).
     */
    public String saveBookFile(MultipartFile file, Long editionId) throws IOException {
        String ext = getExtension(file.getOriginalFilename());
        String filename = "edition_" + editionId + "_" + UUID.randomUUID() + ext;
        Path target = booksPath.resolve(filename);
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        // Возвращаем путь относительно booksPath: только имя файла
        return filename;
    }

    /**
     * Сохраняет обложку. Возвращает имя файла.
     */
    public String saveCover(MultipartFile file, Long editionId) throws IOException {
        String ext = getExtension(file.getOriginalFilename());
        String filename = "cover_" + editionId + "_" + UUID.randomUUID() + ext;
        Path target = coversPath.resolve(filename);
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        return filename;
    }

    /**
     * Получить Path к файлу книги по имени из БД.
     */
    public Path resolveBookPath(String storedName) {
        return booksPath.resolve(storedName).normalize();
    }

    public Path resolveCoverPath(String storedName) {
        return coversPath.resolve(storedName).normalize();
    }

    public void deleteBookFile(String storedName) {
        try {
            Files.deleteIfExists(booksPath.resolve(storedName));
        } catch (IOException e) {
            log.warn("Не удалось удалить файл {}", storedName, e);
        }
    }

    public void deleteCover(String storedName) {
        try {
            Files.deleteIfExists(coversPath.resolve(storedName));
        } catch (IOException e) {
            log.warn("Не удалось удалить обложку {}", storedName, e);
        }
    }

    private String getExtension(String filename) {
        if (filename == null) return "";
        int dot = filename.lastIndexOf('.');
        return dot >= 0 ? filename.substring(dot).toLowerCase() : "";
    }
}