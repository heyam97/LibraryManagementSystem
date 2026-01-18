package com.jhra.library.services.impl;

import com.jhra.library.dtos.Category.CategorySummaryDto;
import com.jhra.library.dtos.Category.CreateCategoryDto;
import com.jhra.library.dtos.Category.UpdateCategoryDto;
import com.jhra.library.entities.Category;
import com.jhra.library.exceptions.BusinessRuleViolationException;
import com.jhra.library.exceptions.ResourceAlreadyExistsException;
import com.jhra.library.exceptions.ResourceNotFoundException;
import com.jhra.library.mappers.EntityMapper;
import com.jhra.library.repositories.BookRepository;
import com.jhra.library.repositories.CategoryRepository;
import com.jhra.library.services.CategoryService;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class CategoryServiceImpl implements CategoryService{
	private final CategoryRepository categoryRepository;
	private final BookRepository bookRepository;
	private final EntityMapper entityMapper;

	public CategorySummaryDto createCategory(CreateCategoryDto dto) {
		if (categoryRepository.existsByNameIgnoreCase(dto.getName())) {
			throw new ResourceAlreadyExistsException("Category already exists with name: " + dto.getName());
		}

		Category category = new Category();
		category.setName(dto.getName());

		return entityMapper.toCategorySummaryDto(
				categoryRepository.save(category));
	}

	public CategorySummaryDto updateCategory(Long categoryId, UpdateCategoryDto dto) {

		Category category = categoryRepository.findById(categoryId)
				.orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + categoryId));

		if (categoryRepository.existsByNameIgnoreCase(dto.getName())
				&& !category.getName().equalsIgnoreCase(dto.getName())) {
			throw new ResourceAlreadyExistsException("Category name already exists : " + dto.getName());
		}

		category.setName(dto.getName());

		return entityMapper.toCategorySummaryDto(
				categoryRepository.save(category));
	}

	public void deleteCategory(Long categoryId) {

		Category category = categoryRepository.findById(categoryId)
				.orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + categoryId));

		if (bookRepository.existsByCategoryId(categoryId)) {
			throw new BusinessRuleViolationException("Cannot delete category with existing books");
		}

		categoryRepository.delete(category);
	}

	public Page<CategorySummaryDto> getAllCategories(Pageable pageable) {
		return categoryRepository.findAll(pageable)
				.map(entityMapper::toCategorySummaryDto);
	}
}
