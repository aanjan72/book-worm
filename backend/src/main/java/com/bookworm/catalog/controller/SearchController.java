package com.bookworm.catalog.controller;

import com.bookworm.catalog.dto.BookCardResponse;
import com.bookworm.catalog.service.BookService;
import com.bookworm.common.dto.PageableResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/search")
@RequiredArgsConstructor
@Tag(name = "Search", description = "Search books by keyword")
public class SearchController {

    private final BookService bookService;

    @GetMapping
    @Operation(summary = "Search books by title or author")
    public ResponseEntity<PageableResponse<BookCardResponse>> search(
            @RequestParam(defaultValue = "") String q,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(bookService.listBooks(Map.of("q", q), pageable));
    }
}
