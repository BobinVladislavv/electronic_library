package com.library.elibrary.repository;

import com.library.elibrary.entity.ReadingHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReadingHistoryRepository extends JpaRepository<ReadingHistory, Long> {

    long countByUserId(Long userId);

    List<ReadingHistory> findByUserIdOrderByReadAtDesc(Long userId);
}