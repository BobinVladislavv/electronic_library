package com.library.elibrary.repository;

import com.library.elibrary.entity.Rating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RatingRepository extends JpaRepository<Rating, Long> {

    Optional<Rating> findByUserIdAndEditionId(Long userId, Long editionId);

    boolean existsByUserIdAndEditionId(Long userId, Long editionId);

    void deleteByUserIdAndEditionId(Long userId, Long editionId);

    @Query("SELECT r FROM Rating r " +
           "JOIN FETCH r.user " +
           "WHERE r.edition.id = :editionId " +
           "ORDER BY r.createdAt DESC")
    List<Rating> findByEditionIdWithUser(@Param("editionId") Long editionId);

    @Query("SELECT AVG(r.score) FROM Rating r WHERE r.edition.id = :editionId")
    Double avgScoreByEdition(@Param("editionId") Long editionId);

    long countByEditionId(Long editionId);

    long countByUserId(Long userId);

    @Query("SELECT r.edition.id, AVG(r.score), COUNT(r) " +
       "FROM Rating r " +
       "GROUP BY r.edition.id " +
       "HAVING COUNT(r) > 0")
    List<Object[]> aggregateByEdition();

    @Query("SELECT r.edition.id, AVG(r.score) " +
           "FROM Rating r " +
           "GROUP BY r.edition.id " +
           "HAVING COUNT(r) >= :minCount " +
           "ORDER BY AVG(r.score) DESC")
    List<Object[]> topByAverageScore(@Param("minCount") long minCount);

    @Query("SELECT r.edition.id, COUNT(r) " +
           "FROM Rating r " +
           "GROUP BY r.edition.id " +
           "ORDER BY COUNT(r) DESC")
    List<Object[]> topByRatingCount();

    @Query("SELECT r FROM Rating r " +
            "WHERE r.user.id = :userId AND r.edition.id IN :editionIds")
    List<Rating> findByUserIdAndEditionIds(@Param("userId") Long userId, @Param("editionIds") List<Long> editionIds);
}