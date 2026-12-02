package com.library.elibrary.repository;

import com.library.elibrary.entity.ReadingHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReadingHistoryRepository extends JpaRepository<ReadingHistory, Long> {

    long countByUserId(Long userId);

    List<ReadingHistory> findByUserIdOrderByReadAtDesc(Long userId);

    Optional<ReadingHistory> findByUserIdAndEditionId(Long userId, Long editionId);

    boolean existsByUserIdAndEditionId(Long userId, Long editionId);

    void deleteByUserIdAndEditionId(Long userId, Long editionId);
}