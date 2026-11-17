package com.library.elibrary.dto;

import lombok.*;

import java.nio.file.Path;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class FileDownloadInfo {

    private Path path;
    private String downloadName;
    private String format;

    public String getContentType() {
        if (format == null) return "application/octet-stream";
        return switch (format.toLowerCase()) {
            case "pdf"  -> "application/pdf";
            case "epub" -> "application/epub+zip";
            case "txt"  -> "text/plain";
            case "jpg", "jpeg" -> "image/jpeg";
            case "png"  -> "image/png";
            case "webp" -> "image/webp";
            default     -> "application/octet-stream";
        };
    }
}