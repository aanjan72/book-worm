package com.bookworm.catalog.controller;

import com.bookworm.catalog.dto.BookCardResponse;
import com.bookworm.catalog.dto.BookDetailResponse;
import com.bookworm.catalog.service.BookService;
import com.bookworm.common.dto.PageableResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/books")
@RequiredArgsConstructor
@Tag(name = "Catalog", description = "Browse and search the book catalog")
public class BookController {

    private final BookService bookService;

    @GetMapping
    @Operation(summary = "List books with optional filters")
    public ResponseEntity<PageableResponse<BookCardResponse>> listBooks(
            @RequestParam Map<String, String> params,
            @PageableDefault(size = 24) Pageable pageable) {
        return ResponseEntity.ok(bookService.listBooks(params, pageable));
    }

    @GetMapping("/bestsellers")
    @Operation(summary = "Get bestseller list")
    public ResponseEntity<PageableResponse<BookCardResponse>> bestsellers(
            @PageableDefault(size = 12) Pageable pageable) {
        return ResponseEntity.ok(bookService.getBestsellers(pageable));
    }

    @GetMapping("/new-releases")
    @Operation(summary = "Get new releases")
    public ResponseEntity<PageableResponse<BookCardResponse>> newReleases(
            @PageableDefault(size = 12) Pageable pageable) {
        return ResponseEntity.ok(bookService.getNewReleases(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get book details")
    public ResponseEntity<BookDetailResponse> getBook(@PathVariable UUID id) {
        return ResponseEntity.ok(bookService.getBook(id));
    }

    @GetMapping("/{id}/related")
    @Operation(summary = "Get related books")
    public ResponseEntity<List<BookCardResponse>> related(@PathVariable UUID id) {
        return ResponseEntity.ok(bookService.getRelated(id, 6));
    }
}
