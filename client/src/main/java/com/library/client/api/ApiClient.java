package com.library.client.api;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.library.client.util.Session;
import com.library.common.dto.PageResponse;

import java.awt.print.Pageable;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;

public class ApiClient {

    public static final String BASE_URL = "http://localhost:8080";

    private static final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private static final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    public static ObjectMapper getMapper() {
        return mapper;
    }

    /** GET-запрос */
    public static <T> T get(String path, Class<T> responseType) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + path))
                .timeout(Duration.ofSeconds(15))
                .GET();

        if (Session.isAuthenticated()) {
            builder.header("Authorization", Session.getBearerHeader());
        }

        HttpResponse<String> response = http.send(
                builder.build(), HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() >= 400) {
            throw new ApiException(response.statusCode(), response.body());
        }
        return mapper.readValue(response.body(), responseType);
    }

    /** POST-запрос с телом */
    public static <T> T post(String path, Object body, Class<T> responseType) throws Exception {
        String json = body == null ? "" : mapper.writeValueAsString(body);

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + path))
                .timeout(Duration.ofSeconds(15))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json));

        if (Session.isAuthenticated()) {
            builder.header("Authorization", Session.getBearerHeader());
        }

        HttpResponse<String> response = http.send(
                builder.build(), HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() >= 400) {
            throw new ApiException(response.statusCode(), response.body());
        }
        // Некоторые POST-эндпоинты не возвращают тело
        if (responseType == Void.class || response.body().isBlank()) {
            return null;
        }
        return mapper.readValue(response.body(), responseType);
    }
    /** PUT-запрос с телом */
    public static <T> T put(String path, Object body, Class<T> responseType) throws Exception {
        String json = body == null ? "" : mapper.writeValueAsString(body);

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + path))
                .timeout(Duration.ofSeconds(15))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json));

        if (Session.isAuthenticated()) {
            builder.header("Authorization", Session.getBearerHeader());
        }

        HttpResponse<String> response = http.send(
                builder.build(), HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() >= 400) {
            throw new ApiException(response.statusCode(), response.body());
        }
        if (responseType == Void.class || response.body().isBlank()) {
            return null;
        }
        return mapper.readValue(response.body(), responseType);
    }

    /** DELETE-запрос */
    public static void delete(String path) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + path))
                .timeout(Duration.ofSeconds(15))
                .DELETE();

        if (Session.isAuthenticated()) {
            builder.header("Authorization", Session.getBearerHeader());
        }

        HttpResponse<String> response = http.send(
                builder.build(), HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() >= 400) {
            throw new ApiException(response.statusCode(), response.body());
        }
    }

    /** Исключение с кодом и телом ответа */
    public static class ApiException extends RuntimeException {
        private final int statusCode;
        private final String body;

        public ApiException(int statusCode, String body) {
            super("HTTP " + statusCode + ": " + body);
            this.statusCode = statusCode;
            this.body = body;
        }

        public int getStatusCode() { return statusCode; }
        public String getBody() { return body; }
    }

    public static <T> PageResponse<T> getPage(String path, Class<T> itemType) throws Exception{
        var typeRef = mapper.getTypeFactory()
                .constructParametricType(PageResponse.class, itemType);

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL+path))
                .timeout(Duration.ofSeconds(15))
                .GET();

        if(Session.isAuthenticated()){
            builder.header("Authorization", Session.getBearerHeader());
        }

        HttpResponse<String> response = http.send(
                builder.build(), HttpResponse.BodyHandlers.ofString());

        if(response.statusCode() >= 400){
            throw new ApiException(response.statusCode(), response.body());
        }

        return mapper.readValue(response.body(), typeRef);
    }
}