package com.bookworm.review.repository;

import com.bookworm.review.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import java.util.UUID;

public interface ReviewRepository extends JpaRepository<Review, UUID> {

    Page<Review> findByBookIdAndStatusAndDeletedAtIsNull(UUID bookId, String status, Pageable pageable);

    boolean existsByBookIdAndUserId(UUID bookId, UUID userId);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.bookId = :bookId AND r.status = 'PUBLISHED' AND r.deletedAt IS NULL")
    Optional<Double> findAverageRating(@Param("bookId") UUID bookId);

    @Query("SELECT COUNT(r) FROM Review r WHERE r.bookId = :bookId AND r.status = 'PUBLISHED' AND r.deletedAt IS NULL")
    int countPublished(@Param("bookId") UUID bookId);
}
