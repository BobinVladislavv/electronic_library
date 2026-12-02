package com.library.elibrary.repository;

import com.library.elibrary.entity.WishlistItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface WishlistRepository extends JpaRepository<WishlistItem, Long> {

    @Query("SELECT w FROM WishlistItem w " +
           "JOIN FETCH w.edition e " +
           "JOIN FETCH e.work wk " +
           "JOIN FETCH wk.author " +
           "LEFT JOIN FETCH wk.genre " +
           "WHERE w.user.id = :userId " +
           "ORDER BY w.addedAt DESC")
    List<WishlistItem> findByUserIdWithEdition(@Param("userId") Long userId);

    Optional<WishlistItem> findByUserIdAndEditionId(Long userId, Long editionId);

    boolean existsByUserIdAndEditionId(Long userId, Long editionId);

    void deleteByUserIdAndEditionId(Long userId, Long editionId);

    long countByEditionId(Long editionId);

    long countByUserId(Long userId);

    @Query("SELECT w.edition.id, COUNT(w) " +
       "FROM WishlistItem w " +
       "GROUP BY w.edition.id " +
       "ORDER BY COUNT(w) DESC")
    List<Object[]> topByWishlistCount();

    @Query("SELECT w.edition.id FROM WishlistItem w " +
            "WHERE w.user.id = :userId AND w.edition.id IN :editionIds")
    List<Long> findEditionIdsInWishlist(@Param("userId")Long userId, @Param("editionIds") List<Long> editionIds);
}