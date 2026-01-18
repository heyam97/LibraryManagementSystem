package com.jhra.library.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.jhra.library.dtos.Category.CategorySummaryDto;
import com.jhra.library.dtos.Category.CreateCategoryDto;
import com.jhra.library.dtos.Category.UpdateCategoryDto;

public interface CategoryService {

  public CategorySummaryDto createCategory(CreateCategoryDto dto);

  public CategorySummaryDto updateCategory(Long categoryId, UpdateCategoryDto dto);

  public void deleteCategory(Long categoryId);

  public Page<CategorySummaryDto> getAllCategories(Pageable pageable);
  
}
