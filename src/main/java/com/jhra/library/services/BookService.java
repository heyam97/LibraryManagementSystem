package com.jhra.library.services;

import java.util.Optional;

import org.springframework.data.domain.Page;

import com.jhra.library.dtos.Book.BookCreateRequestDto;
import com.jhra.library.dtos.Book.FilteredBookDto;

public interface BookService {

  public Page<FilteredBookDto> getFilteredBooks(String title, Long authorId, Long categoryId, int page, int size);

	public boolean existsById(Long bookId);

	public Optional<FilteredBookDto> getBookById(Long bookId);

	public Optional<FilteredBookDto> createBook(BookCreateRequestDto bookCreateRequestDto);

	public void deleteBook(Long bookId);

	public FilteredBookDto updateBook(Long bookId, BookCreateRequestDto bookCreateRequestDto);

	public void decreaseAvailableCopies(Long bookId);

	public void increaseAvailableCopies(Long bookId);
  
}
