package com.library.elibrary.service;

import com.library.common.dto.AuthorDto;
import com.library.elibrary.entity.Author;
import com.library.elibrary.exception.ResourceNotFoundException;
import org.springframework.transaction.annotation.Transactional;
import com.library.elibrary.repository.AuthorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthorService {

    private final AuthorRepository authorRepository;

    public List<AuthorDto> findAll() {
        return authorRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    public List<AuthorDto> searchByLastName(String query) {
        return authorRepository.findByLastNameContainingIgnoreCase(query).stream()
                .map(this::toDto)
                .toList();
    }

    public AuthorDto findById(Long id) {
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Автор не найден: id=" + id));
        return toDto(author);
    }

    private AuthorDto toDto(Author a) {
        return new AuthorDto(
                a.getId(), a.getLastName(), a.getFirstName(),
                a.getMiddleName(), a.getBirthYear()
        );
    }

    @Transactional
    public Author findOrCreate(String lastName, String firstName, String middleName, Integer birthYear) {
        // Ищем по ФИО
        var existing = authorRepository.findAll().stream()
                .filter(a -> eq(a.getLastName(), lastName)
                        && eq(a.getFirstName(), firstName)
                        && eqNullable(a.getMiddleName(), middleName))
                .findFirst();
        if (existing.isPresent()) return existing.get();

        Author a = new Author();
        a.setLastName(lastName);
        a.setFirstName(firstName);
        a.setMiddleName(middleName);
        a.setBirthYear(birthYear);
        return authorRepository.save(a);
    }

    private boolean eq(String a, String b) {
        return a != null && a.equalsIgnoreCase(b);
    }

    private boolean eqNullable(String a, String b) {
        if (a == null && b == null) return true;
        if (a == null || b == null) return false;
        return a.equalsIgnoreCase(b);
    }
}