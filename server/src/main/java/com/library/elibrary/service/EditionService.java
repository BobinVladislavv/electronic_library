package com.library.elibrary.service;

import com.library.common.dto.CreateEditionFullDto;
import com.library.common.dto.EditionCreateDto;
import com.library.common.dto.EditionDto;
import com.library.elibrary.dto.EditionFilter;
import com.library.elibrary.dto.FileDownloadInfo;
import com.library.elibrary.entity.*;
import com.library.elibrary.exception.ResourceNotFoundException;
import com.library.elibrary.repository.*;
import com.library.elibrary.repository.spec.EditionSpecifications;
import com.library.elibrary.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EditionService {

    private final EditionRepository editionRepository;
    private final WorkRepository workRepository;
    private final RatingRepository ratingRepository;
    private final WishlistRepository wishlistRepository;
    private final ReadingHistoryRepository readingHistoryRepository;
    private final CurrentUserService currentUserService;
    private final FileStorageService fileStorageService;

    private final AuthorService authorService;
    private final GenreService genreService;
    private final WorkService workService;

    public Page<EditionDto> findAll(EditionFilter filter, Pageable page, String sortBy, String direction) {
        Pageable pageable = PageRequest.of(
                page.getPageNumber(),
                page.getPageSize(),
                buildSort(sortBy, direction)
        );
        Specification<Edition> spec = EditionSpecifications.build(filter);

        Page<Edition> editionsPage = editionRepository.findAll(spec, pageable);
        List<Edition> content = editionsPage.getContent();

        if(content.isEmpty())
            return editionsPage.map(e -> toDto(e, null));

        List<Long> editionIds = content.stream().map(Edition::getId).toList();

        User me = currentUserService.getCurrentUserOrNull();
        Map<Long, Short> myRatingMap = new HashMap<>();
        Set<Long> wishlistSet = new HashSet<>();
        Set<Long> readSet = new HashSet<>();

        if (me != null)
        {
            List<Rating> myRatings = ratingRepository.findByUserIdAndEditionIds(me.getId(), editionIds);
            myRatingMap = myRatings.stream()
                    .collect(Collectors.toMap(
                            r -> r.getEdition().getId(),
                            Rating::getScore
                    ));

            List<Long> wishlistIds = wishlistRepository.findEditionIdsInWishlist(me.getId(), editionIds);
            wishlistSet = new HashSet<>(wishlistIds);

            List<Long> readIds = readingHistoryRepository.findReadEditionIds(me.getId(), editionIds);
            readSet = new HashSet<>(readIds);
        }

        final Map<Long, Short> finalRatingMap = myRatingMap;
        final Set<Long> finalWishlistSet = wishlistSet;
        final Set<Long> finalReadSet = readSet;

        return editionsPage.map(e -> toDto(e, me, finalRatingMap, finalWishlistSet, finalReadSet));
    }

    public EditionDto findById(Long id) {
        Edition e = editionRepository.findByIdWithWork(id)
                .orElseThrow(() -> new ResourceNotFoundException("Издание не найдено: id=" + id));
        User me = currentUserService.getCurrentUserOrNull();
        return toDto(e, me);
    }

    @Transactional
    public EditionDto create(EditionCreateDto dto) {
        Work work = workRepository.findById(dto.getWorkId())
                .orElseThrow(() -> new ResourceNotFoundException("Произведение не найдено: id=" + dto.getWorkId()));

        Edition e = new Edition();
        e.setWork(work);
        e.setTitle(dto.getTitle());
        e.setPublisher(dto.getPublisher());
        e.setPublishYear(dto.getPublishYear());
        e.setIsbn(dto.getIsbn());
        e.setPages(dto.getPages());
        e.setFilePath(dto.getFilePath());
        e.setFileFormat(dto.getFileFormat());
        e.setFileSize(dto.getFileSize());
        e.setCoverPath(dto.getCoverPath());
        e.setUploadDate(LocalDateTime.now());

        e = editionRepository.save(e);
        return toDto(e, null);
    }

    @Transactional
    public void delete(Long id) {
        if (!editionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Издание не найдено: id=" + id);
        }
        editionRepository.deleteById(id);
    }

    @Transactional
    public EditionDto updateFull(Long editionId, CreateEditionFullDto dto) {
        Edition e = editionRepository.findById(editionId)
                .orElseThrow(() -> new ResourceNotFoundException("Издание не найдено: id=" + editionId));

        // 1. Автор — найти или создать
        Author author = authorService.findOrCreate(
                dto.getAuthorLastName(),
                dto.getAuthorFirstName(),
                dto.getAuthorMiddleName(),
                dto.getAuthorBirthYear());

        // 2. Жанр
        Genre genre = null;
        if (dto.getGenreId() != null) {
            genre = genreService.findById(dto.getGenreId());
        }

        // 3. Произведение — найти или создать
        Work work = workService.findOrCreate(
                author,
                dto.getWorkTitle(),
                genre,
                dto.getWrittenYear(),
                dto.getDescription());

        // 4. Обновить издание
        e.setWork(work);
        e.setTitle(dto.getEditionTitle());
        e.setPublisher(dto.getPublisher());
        e.setPublishYear(dto.getPublishYear());
        e.setIsbn(dto.getIsbn());
        e.setPages(dto.getPages());
        e = editionRepository.save(e);

        return toDto(e, null);
    }

    @Transactional
    public EditionDto uploadBookFile(Long editionId, MultipartFile file) throws IOException {
        Edition e = editionRepository.findById(editionId)
                .orElseThrow(() -> new ResourceNotFoundException("Издание не найдено: id=" + editionId));

        // Удалить старый файл, если был
        if (e.getFilePath() != null) {
            fileStorageService.deleteBookFile(e.getFilePath());
        }

        String storedName = fileStorageService.saveBookFile(file, editionId);
        e.setFilePath(storedName);
        e.setFileFormat(getExtension(file.getOriginalFilename()).replace(".", "").toUpperCase());
        e.setFileSize(file.getSize());
        e = editionRepository.save(e);

        return toDto(e, null);
    }

    @Transactional
    public EditionDto uploadCover(Long editionId, MultipartFile file) throws IOException {
        Edition e = editionRepository.findById(editionId)
                .orElseThrow(() -> new ResourceNotFoundException("Издание не найдено: id=" + editionId));

        if (e.getCoverPath() != null) {
            fileStorageService.deleteCover(e.getCoverPath());
        }

        String storedName = fileStorageService.saveCover(file, editionId);
        e.setCoverPath(storedName);
        e = editionRepository.save(e);

        return toDto(e, null);
    }

    public FileDownloadInfo downloadBook(Long editionId) {
        Edition e = editionRepository.findById(editionId)
                .orElseThrow(() -> new ResourceNotFoundException("Издание не найдено: id=" + editionId));

        if (e.getFilePath() == null) {
            throw new ResourceNotFoundException("Файл не загружен для издания id=" + editionId);
        }

        Path path = fileStorageService.resolveBookPath(e.getFilePath());
        if (!Files.exists(path)) {
            throw new ResourceNotFoundException("Файл отсутствует на диске: " + e.getFilePath());
        }

        String downloadName = e.getTitle() + "." + e.getFileFormat().toLowerCase();
        return new FileDownloadInfo(path, downloadName, e.getFileFormat());
    }

    public FileDownloadInfo downloadCover(Long editionId) {
        Edition e = editionRepository.findById(editionId)
                .orElseThrow(() -> new ResourceNotFoundException("Издание не найдено: id=" + editionId));

        if (e.getCoverPath() == null) {
            throw new ResourceNotFoundException("Обложка не загружена");
        }

        Path path = fileStorageService.resolveCoverPath(e.getCoverPath());
        if (!Files.exists(path)) {
            throw new ResourceNotFoundException("Обложка отсутствует на диске");
        }

        String ext = e.getCoverPath().substring(e.getCoverPath().lastIndexOf('.'));
        return new FileDownloadInfo(path, "cover" + ext, ext.replace(".", "").toUpperCase());
    }

    private String getExtension(String filename) {
        if (filename == null) return "";
        int dot = filename.lastIndexOf('.');
        return dot >= 0 ? filename.substring(dot) : "";
    }

    private EditionDto toDto(Edition e, User me) {
        EditionDto dto = new EditionDto();
        dto.setId(e.getId());
        if (e.getWork() != null) {
            dto.setWorkId(e.getWork().getId());
            dto.setWorkTitle(e.getWork().getTitle());
            dto.setDescription(e.getWork().getDescription());
            if (e.getWork().getAuthor() != null) {
                var a = e.getWork().getAuthor();
                StringBuilder sb = new StringBuilder(a.getLastName());
                if (a.getFirstName() != null) sb.append(" ").append(a.getFirstName());
                if (a.getMiddleName() != null) sb.append(" ").append(a.getMiddleName());
                dto.setAuthorFullName(sb.toString());
            }
            if (e.getWork().getGenre() != null) {
                dto.setGenreName(e.getWork().getGenre().getName());
            }
        }
        dto.setTitle(e.getTitle());
        dto.setPublisher(e.getPublisher());
        dto.setPublishYear(e.getPublishYear());
        dto.setIsbn(e.getIsbn());
        dto.setPages(e.getPages());
        dto.setFileFormat(e.getFileFormat());
        dto.setFileSize(e.getFileSize());
        dto.setCoverPath(e.getCoverPath());
        dto.setUploadDate(e.getUploadDate());

        // Рейтинг
        Double avg = e.getAverageRating();
        dto.setAverageRating(avg == null ? 0.0 : Math.round(avg * 10.0) / 10.0);
        dto.setRatingCount(e.getRatingCount());

        // Персональные данные — только для авторизованных
        if (me != null) {
            Short my = ratingRepository.findByUserIdAndEditionId(me.getId(), e.getId())
                    .map(Rating::getScore).orElse(null);
            dto.setMyRating(my);
            dto.setInWishlist(wishlistRepository.existsByUserIdAndEditionId(me.getId(), e.getId()));
            dto.setRead(readingHistoryRepository.existsByUserIdAndEditionId(me.getId(), e.getId()));
        } else {
            dto.setInWishlist(false);
            dto.setRead(false);
        }

        return dto;
    }

    private EditionDto toDto(Edition e, User me,
                             Map<Long, Short> rMap,
                             Set<Long> wSet, Set<Long> rhSet) {
        EditionDto dto = new EditionDto();
        dto.setId(e.getId());
        if (e.getWork() != null) {
            dto.setWorkId(e.getWork().getId());
            dto.setWorkTitle(e.getWork().getTitle());
            dto.setDescription(e.getWork().getDescription());
            if (e.getWork().getAuthor() != null) {
                var a = e.getWork().getAuthor();
                StringBuilder sb = new StringBuilder(a.getLastName());
                if (a.getFirstName() != null) sb.append(" ").append(a.getFirstName());
                if (a.getMiddleName() != null) sb.append(" ").append(a.getMiddleName());
                dto.setAuthorFullName(sb.toString());
            }
            if (e.getWork().getGenre() != null) {
                dto.setGenreName(e.getWork().getGenre().getName());
            }
        }
        dto.setTitle(e.getTitle());
        dto.setPublisher(e.getPublisher());
        dto.setPublishYear(e.getPublishYear());
        dto.setIsbn(e.getIsbn());
        dto.setPages(e.getPages());
        dto.setFileFormat(e.getFileFormat());
        dto.setFileSize(e.getFileSize());
        dto.setCoverPath(e.getCoverPath());
        dto.setUploadDate(e.getUploadDate());

        // Рейтинг
        Double avg = e.getAverageRating();
        dto.setAverageRating(avg == null ? 0.0 : Math.round(avg * 10.0) / 10.0);
        dto.setRatingCount(e.getRatingCount());

        // Персональные данные — только для авторизованных
        if (me != null) {
            dto.setMyRating(rMap.get(e.getId()));
            dto.setInWishlist(wSet.contains((e.getId())));
            dto.setRead(rhSet.contains(e.getId()));
        } else {
            dto.setInWishlist(false);
            dto.setRead(false);
        }

        return dto;
    }

    @Transactional
    public EditionDto createFull(CreateEditionFullDto dto) {
        // 1. Автор — найти или создать
        Author author = authorService.findOrCreate(
                dto.getAuthorLastName(),
                dto.getAuthorFirstName(),
                dto.getAuthorMiddleName(),
                dto.getAuthorBirthYear());

        // 2. Жанр — по id или по названию
        Genre genre = null;
        if (dto.getGenreId() != null) {
            genre = genreService.findById(dto.getGenreId());
        } else if (dto.getGenreName() != null && !dto.getGenreName().isBlank()) {
            genre = genreService.findOrCreateByName(dto.getGenreName());
        }

        // 3. Произведение — найти или создать
        Work work = workService.findOrCreate(
                author,
                dto.getWorkTitle(),
                genre,
                dto.getWrittenYear(),
                dto.getDescription());

        // 4. Издание
        Edition e = new Edition();
        e.setWork(work);
        e.setTitle(dto.getEditionTitle());
        e.setPublisher(dto.getPublisher());
        e.setPublishYear(dto.getPublishYear());
        e.setIsbn(dto.getIsbn());
        e.setPages(dto.getPages());
        e.setUploadDate(LocalDateTime.now());
        e = editionRepository.save(e);

        return toDto(e, null);
    }

    private Sort buildSort(String sortBy, String direction){
        if(sortBy == null || sortBy.isBlank()) return Sort.unsorted();

        Sort.Direction dir = "desc".equalsIgnoreCase(direction)
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;

        String field = switch (sortBy){
            case "title" -> "title";
            case "author" -> "work.author.lastName";
            case "year" -> "publishYear";
            case "date" -> "uploadDate";
            case "genre" -> "work.genre.name";
            case "rating" -> "averageRating";
            default -> "id";
        };

        return Sort.by(dir, field);
    }
    
}