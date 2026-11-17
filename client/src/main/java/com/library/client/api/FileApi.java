package com.library.client.api;

import com.library.client.util.Session;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class FileApi {

    private static final HttpClient http = HttpClient.newHttpClient();

    /**
     * Скачивает файл книги во временную папку и возвращает путь к нему.
     */
    public static Path downloadEdition(Long editionId, String title, String format) throws IOException, InterruptedException {
        String url = ApiClient.BASE_URL + "/api/editions/" + editionId + "/download";

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(java.time.Duration.ofMinutes(2))
                .GET();

        if (Session.isAuthenticated()) {
            builder.header("Authorization", Session.getBearerHeader());
        }

        HttpResponse<InputStream> response = http.send(
                builder.build(), HttpResponse.BodyHandlers.ofInputStream());

        if (response.statusCode() >= 400) {
            throw new IOException("HTTP " + response.statusCode() + " — не удалось скачать файл");
        }

        // Определяем расширение
        String ext = format != null && !format.isBlank()
                ? "." + format.toLowerCase()
                : ".pdf";

        // Имя файла: безопасное (убираем запрещённые символы Windows)
        String safeTitle = title == null ? "edition_" + editionId : title;
        safeTitle = safeTitle.replaceAll("[\\\\/:*?\"<>|]", "_");
        if (safeTitle.length() > 100) {
            safeTitle = safeTitle.substring(0, 100);
        }
        String filename = "edition_" + editionId + "_" + safeTitle + ext;

        // Папка во временной директории
        Path dir = Paths.get(System.getProperty("java.io.tmpdir"), "elibrary");
        Files.createDirectories(dir);

        Path target = dir.resolve(filename);
        try (InputStream in = response.body()) {
            Files.copy(in, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }

        return target;
    }
}