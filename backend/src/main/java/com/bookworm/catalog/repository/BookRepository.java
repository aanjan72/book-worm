package com.bookworm.catalog.repository;

import com.bookworm.catalog.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import java.util.UUID;

public interface BookRepository extends JpaRepository<Book, UUID>, JpaSpecificationExecutor<Book> {

    Optional<Book> findByIdAndDeletedAtIsNull(UUID id);

    @Query("SELECT b FROM Book b WHERE b.deletedAt IS NULL AND b.available = true ORDER BY b.totalSales DESC")
    Page<Book> findBestsellers(Pageable pageable);

    @Query("SELECT b FROM Book b WHERE b.deletedAt IS NULL AND b.available = true ORDER BY b.publishedDate DESC NULLS LAST")
    Page<Book> findNewReleases(Pageable pageable);

    @Query("SELECT DISTINCT b FROM Book b JOIN b.categories c WHERE c.id IN " +
           "(SELECT c2.id FROM Book b2 JOIN b2.categories c2 WHERE b2.id = :bookId) " +
           "AND b.id != :bookId AND b.deletedAt IS NULL AND b.available = true")
    Page<Book> findRelated(@Param("bookId") UUID bookId, Pageable pageable);

    @Query("SELECT b FROM Book b WHERE b.deletedAt IS NULL AND b.available = true AND " +
           "(LOWER(b.title) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "EXISTS (SELECT 1 FROM b.authors a WHERE LOWER(a.name) LIKE LOWER(CONCAT('%', :q, '%'))))")
    Page<Book> search(@Param("q") String query, Pageable pageable);
}
