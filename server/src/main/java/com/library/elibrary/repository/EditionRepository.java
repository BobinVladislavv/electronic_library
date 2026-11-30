package com.library.elibrary.repository;

import com.library.elibrary.entity.Edition;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EditionRepository extends
        JpaRepository<Edition, Long>, JpaSpecificationExecutor<Edition> {

    @Query("SELECT e FROM Edition e " +
           "JOIN FETCH e.work w " +
           "JOIN FETCH w.author " +
           "LEFT JOIN FETCH w.genre")
    List<Edition> findAllWithWork();

    @Query("SELECT e FROM Edition e " +
           "JOIN FETCH e.work w " +
           "JOIN FETCH w.author " +
           "LEFT JOIN FETCH w.genre " +
           "WHERE e.work.id = :workId")
    Page<Edition> findByWorkIdWithWork(@Param("workId") Long workId);

    @Query("SELECT e FROM Edition e " +
           "JOIN FETCH e.work w " +
           "JOIN FETCH w.author " +
           "LEFT JOIN FETCH w.genre " +
           "WHERE LOWER(e.title) LIKE LOWER(CONCAT('%', :title, '%'))")
    List<Edition> searchByTitle(@Param("title") String title);

    @Query("SELECT e FROM Edition e " +
           "JOIN FETCH e.work w " +
           "JOIN FETCH w.author " +
           "LEFT JOIN FETCH w.genre " +
           "WHERE e.id = :id")
    Optional<Edition> findByIdWithWork(@Param("id") Long id);

    List<Edition> findByFileFormatIgnoreCase(String fileFormat);

    @EntityGraph(attributePaths = {"work", "work.author","work.genre"})
    Page<Edition> findAll(Specification<Edition> spec, Pageable pageable);
}