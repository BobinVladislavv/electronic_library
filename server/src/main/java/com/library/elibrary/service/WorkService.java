package com.library.elibrary.service;

import com.library.common.dto.WorkDto;
import com.library.elibrary.entity.Author;
import com.library.elibrary.entity.Genre;
import com.library.elibrary.entity.Work;
import com.library.elibrary.exception.ResourceNotFoundException;
import com.library.elibrary.repository.AuthorRepository;
import com.library.elibrary.repository.GenreRepository;
import com.library.elibrary.repository.WorkRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true) 
public class WorkService {

    private final WorkRepository workRepository;
    private final AuthorRepository authorRepository;
    private final GenreRepository genreRepository;

    public List<WorkDto> findAll() {
    return workRepository.findAllWithAuthorAndGenre().stream().map(this::toDto).toList();
}

public List<WorkDto> searchByTitle(String title) {
    return workRepository.searchByTitle(title).stream().map(this::toDto).toList();
}

    public WorkDto findById(Long id) {
        Work work = workRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Произведение не найдено: id=" + id));
        return toDto(work);
    }

    private WorkDto toDto(Work w) {
        WorkDto dto = new WorkDto();
        dto.setId(w.getId());
        dto.setTitle(w.getTitle());
        dto.setWrittenYear(w.getWrittenYear());
        dto.setDescription(w.getDescription());

        if (w.getAuthor() != null) {
            dto.setAuthorId(w.getAuthor().getId());
            StringBuilder sb = new StringBuilder(w.getAuthor().getLastName());
            if (w.getAuthor().getFirstName() != null)
                sb.append(" ").append(w.getAuthor().getFirstName());
            if (w.getAuthor().getMiddleName() != null)
                sb.append(" ").append(w.getAuthor().getMiddleName());
            dto.setAuthorFullName(sb.toString());
        }
        if (w.getGenre() != null) {
            dto.setGenreId(w.getGenre().getId());
            dto.setGenreName(w.getGenre().getName());
        }
        return dto;
    }
    @Transactional
    public Work findOrCreate(Author author, String title, Genre genre,
                            Integer writtenYear, String description) {
        var existing = workRepository.findAll().stream()
                .filter(w -> w.getAuthor() != null
                        && w.getAuthor().getId().equals(author.getId())
                        && w.getTitle().equalsIgnoreCase(title))
                .findFirst();
        if (existing.isPresent()) return existing.get();

        Work w = new Work();
        w.setAuthor(author);
        w.setTitle(title);
        w.setGenre(genre);
        w.setWrittenYear(writtenYear);
        w.setDescription(description);
        return workRepository.save(w);
    }
}