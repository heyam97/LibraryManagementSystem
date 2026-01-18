package com.jhra.library.controllers;

import java.net.URI;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.jhra.library.dtos.Book.BookCreateRequestDto;
import com.jhra.library.dtos.Book.FilteredBookDto;
import com.jhra.library.exceptions.BusinessRuleViolationException;
import com.jhra.library.exceptions.ResourceNotFoundException;
import com.jhra.library.services.BookService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;



@RequiredArgsConstructor
@RestController
@RequestMapping("/api/books")
public class BookController {

	private final BookService bookService;

	@GetMapping("/search")
	public ResponseEntity<Page<FilteredBookDto>> searchBooks(
			@RequestParam(required = false, defaultValue = "") String title,
			@RequestParam(required = false) Long authorId,
			@RequestParam(required = false) Long categoryId,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		Page<FilteredBookDto> books = bookService.getFilteredBooks(title, authorId, categoryId, page, size);
		return ResponseEntity.ok(books);
	}

	@GetMapping("/{id}")
	public ResponseEntity<FilteredBookDto> getBookById(@PathVariable Long id) {

		FilteredBookDto bookDto = bookService.getBookById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Book not found with ID: " + id));

		return ResponseEntity.ok(bookDto);
	}
	

	@PostMapping
	public ResponseEntity<FilteredBookDto> createBook(@Valid @RequestBody BookCreateRequestDto bookCreateRequestDto) {

		if (bookCreateRequestDto.availableCopies() > bookCreateRequestDto.totalCopies()) {
			throw new BusinessRuleViolationException("Available copies cannot exceed total copies");
		}

		FilteredBookDto filteredBookDto = bookService.createBook(bookCreateRequestDto)
				.orElseThrow(() -> new BusinessRuleViolationException("Failed to create book"));

		return ResponseEntity.created( URI.create("/api/books/" + filteredBookDto.getId()) )
				.body(filteredBookDto);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
		bookService.deleteBook(id);
		return ResponseEntity.noContent().build();
	}

	@PutMapping("/{id}")
	public ResponseEntity<FilteredBookDto> updateBook(@PathVariable Long id,@Valid @RequestBody BookCreateRequestDto bookCreateRequestDto) {
		
		if (bookCreateRequestDto.availableCopies() > bookCreateRequestDto.totalCopies()) {
			throw new BusinessRuleViolationException("Available copies cannot exceed total copies");
		}

		FilteredBookDto updatedBookDto = bookService.updateBook(id, bookCreateRequestDto);
		
		return ResponseEntity.ok(updatedBookDto);
	}
}
