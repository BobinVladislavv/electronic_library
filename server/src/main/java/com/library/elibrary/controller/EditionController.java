package com.library.elibrary.controller;

import com.library.common.dto.CreateEditionFullDto;
import com.library.common.dto.EditionCreateDto;
import com.library.common.dto.EditionDto;
import com.library.elibrary.dto.EditionFilter;
import com.library.elibrary.dto.FileDownloadInfo;
import com.library.elibrary.service.EditionService;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.core.io.InputStreamResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import java.io.IOException;

@RestController
@RequestMapping("/api/editions")
@RequiredArgsConstructor
public class EditionController {

    private final EditionService editionService;

    @GetMapping
    public Page<EditionDto> getAll(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Long workId,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long genreId,
            @RequestParam(required = false) Integer yearFrom,
            @RequestParam(required = false) Integer yearTo,
            @RequestParam(required = false) Double minRating,
            @RequestParam(defaultValue = "id")    String sortBy,
            @RequestParam(defaultValue = "desc")  String direction,
            @PageableDefault(size = 20)Pageable pageable)  {


        EditionFilter filter = new EditionFilter(search, genreId, yearFrom, yearTo, minRating);
        return editionService.findAll(filter, pageable, sortBy, direction);
    }

    @GetMapping("/{id}")
    public EditionDto getById(@PathVariable Long id) {
        return editionService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EditionDto create(@Valid @RequestBody EditionCreateDto dto) {
        return editionService.create(dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        editionService.delete(id);
    }

    @PostMapping("/{id}/upload")
    
    @Operation(summary = "Загрузить файл книги (ADMIN)")
    public EditionDto uploadBookFile(@PathVariable Long id,
                                    @RequestParam("file") MultipartFile file) throws IOException {
        return editionService.uploadBookFile(id, file);
    }

    @PostMapping("/{id}/cover")
    @Operation(summary = "Загрузить обложку издания (ADMIN)")
    public EditionDto uploadCover(@PathVariable Long id,
                                @RequestParam("file") MultipartFile file) throws IOException {
        return editionService.uploadCover(id, file);
    }

    @PutMapping("/{id}/full")
    @Operation(summary = "Обновить книгу целиком (ADMIN/METHODIST)")
    public EditionDto updateFull(@PathVariable Long id,
                                @Valid @RequestBody CreateEditionFullDto dto) {
        return editionService.updateFull(id, dto);
    }

    @GetMapping("/{id}/download")
    @Operation(summary = "Скачать файл книги")
    public ResponseEntity<Resource> downloadBook(@PathVariable Long id) throws IOException {
        FileDownloadInfo info = editionService.downloadBook(id);
        Resource resource = new InputStreamResource(Files.newInputStream(info.getPath()));

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + info.getDownloadName() + "\"")
                .contentType(MediaType.parseMediaType(info.getContentType()))
                .contentLength(Files.size(info.getPath()))
                .body(resource);
    }

    @GetMapping("/{id}/read")
    @Operation(summary = "Открыть файл книги в браузере (inline)")
    public ResponseEntity<Resource> readBook(@PathVariable Long id) throws IOException {
        FileDownloadInfo info = editionService.downloadBook(id);
        Resource resource = new InputStreamResource(Files.newInputStream(info.getPath()));

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + info.getDownloadName() + "\"")
                .contentType(MediaType.parseMediaType(info.getContentType()))
                .contentLength(Files.size(info.getPath()))
                .body(resource);
    }

    @GetMapping("/{id}/cover")
    @Operation(summary = "Получить обложку издания")
    public ResponseEntity<Resource> getCover(@PathVariable Long id) throws IOException {
        FileDownloadInfo info = editionService.downloadCover(id);
        Resource resource = new InputStreamResource(Files.newInputStream(info.getPath()));

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + info.getDownloadName() + "\"")
                .contentType(MediaType.parseMediaType(info.getContentType()))
                .contentLength(Files.size(info.getPath()))
                .body(resource);
    }
    @PostMapping("/full")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Создать книгу целиком (автор + произведение + издание)")
    public EditionDto createFull(@Valid @RequestBody CreateEditionFullDto dto) {
        return editionService.createFull(dto);
    }
}