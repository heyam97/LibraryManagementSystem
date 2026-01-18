package com.jhra.library.controllers;

import com.jhra.library.dtos.Category.CategorySummaryDto;
import com.jhra.library.dtos.Category.CreateCategoryDto;
import com.jhra.library.dtos.Category.UpdateCategoryDto;
import com.jhra.library.services.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    public Page<CategorySummaryDto> getAllCategories(
            @PageableDefault(size = 10) Pageable pageable
    ) {
        return categoryService.getAllCategories(pageable);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategorySummaryDto createCategory(
            @Valid @RequestBody CreateCategoryDto dto
    ) {
        return categoryService.createCategory(dto);
    }

    @PutMapping("/{id}")
    public CategorySummaryDto updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCategoryDto dto
    ) {
        return categoryService.updateCategory(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
    }
}

