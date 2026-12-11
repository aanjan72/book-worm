package com.bookworm.catalog.controller;

import com.bookworm.catalog.dto.CategoryResponse;
import com.bookworm.catalog.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
@Tag(name = "Categories", description = "Book category navigation")
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    @Operation(summary = "List all categories")
    public ResponseEntity<Map<String, List<CategoryResponse>>> getAll() {
        return ResponseEntity.ok(Map.of("categories", categoryService.getAll()));
    }
}
