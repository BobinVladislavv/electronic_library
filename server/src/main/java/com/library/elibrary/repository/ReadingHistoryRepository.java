package com.library.elibrary.repository;

import com.library.elibrary.entity.ReadingHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ReadingHistoryRepository extends JpaRepository<ReadingHistory, Long> {

    long countByUserId(Long userId);

    List<ReadingHistory> findByUserIdOrderByReadAtDesc(Long userId);

    Optional<ReadingHistory> findByUserIdAndEditionId(Long userId, Long editionId);

    boolean existsByUserIdAndEditionId(Long userId, Long editionId);

    void deleteByUserIdAndEditionId(Long userId, Long editionId);

    @Query("SELECT rh.edition.id FROM ReadingHistory rh " +
            "WHERE rh.user.id = :userId AND rh.edition.id IN :editionIds")
    List<Long> findReadEditionIds(@Param("userId") Long userId,
                                  @Param("editionIds") List<Long> editionIds);
}