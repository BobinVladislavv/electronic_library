package com.library.elibrary.repository;

import com.library.elibrary.entity.Work;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface WorkRepository extends JpaRepository<Work, Long> {

    @Query("SELECT w FROM Work w " +
           "JOIN FETCH w.author a " +
           "LEFT JOIN FETCH w.genre " +
           "WHERE LOWER(w.title) LIKE LOWER(CONCAT('%', :title, '%'))")
    List<Work> searchByTitle(@Param("title") String title);

    @Query("SELECT w FROM Work w " +
           "JOIN FETCH w.author " +
           "LEFT JOIN FETCH w.genre")
    List<Work> findAllWithAuthorAndGenre();
}