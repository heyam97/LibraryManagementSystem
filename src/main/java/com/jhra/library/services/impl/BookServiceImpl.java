package com.jhra.library.services.impl;

import java.util.List;
import java.util.Optional;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jhra.library.dtos.Book.BookCreateRequestDto;
import com.jhra.library.dtos.Book.FilteredBookDto;
import com.jhra.library.entities.Author;
import com.jhra.library.entities.Book;
import com.jhra.library.entities.Category;
import com.jhra.library.enums.BorrowRecordStatus;
import com.jhra.library.exceptions.BusinessRuleViolationException;
import com.jhra.library.exceptions.ResourceAlreadyExistsException;
import com.jhra.library.exceptions.ResourceNotFoundException;
import com.jhra.library.mappers.EntityMapper;
import com.jhra.library.repositories.BookRepository;
import com.jhra.library.repositories.BorrowRecordRepository;
import com.jhra.library.services.BookService;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class BookServiceImpl implements BookService{

	//TODO: Don't depend on BorrowRecordRepoitory directly, use BorrowRecordService 
	/* 
		@jihadalomoush
		I think of creating a class called BookServiceClient, that will contain (Other Services ) in that way i will fix the crcuilar dependency.
		and get rid of the direct dependency on BorrowRecordRepository.
	*/
	private final BookRepository bookRepository;
	private final BorrowRecordRepository borrowRecordRepository;
	private final EntityMapper entityMapper;
	private final EntityManager entityManager;

	public Page<FilteredBookDto> getFilteredBooks(String title, Long authorId, Long categoryId, int page, int size) {
		return bookRepository.searchBooks(title, authorId, categoryId, PageRequest.of(page, size))
				.map(entityMapper::toFilteredBookDto);
	}

	public boolean existsById(Long bookId) {
		return bookRepository.existsById(bookId);
	}

	public Optional<FilteredBookDto> getBookById(Long bookId) {
		return bookRepository.findById(bookId)
				.map(entityMapper::toFilteredBookDto);
	}

	public Optional<FilteredBookDto> createBook(BookCreateRequestDto bookCreateRequestDto) {

		//get Author and Category references
		Author author = entityManager.getReference(Author.class, bookCreateRequestDto.authorId());
		Category category = entityManager.getReference(Category.class, bookCreateRequestDto.categoryId());

		if (bookRepository.existsByIsbn(bookCreateRequestDto.isbn())) {
			throw new ResourceAlreadyExistsException("Book with ISBN already exists: " + bookCreateRequestDto.isbn());
		}

		//create book entity
		Book book = new Book();
		book.setTitle(bookCreateRequestDto.title());
		book.setAuthor(author);
		book.setCategory(category);
		book.setTotalCopies(bookCreateRequestDto.totalCopies());
		book.setAvailableCopies(bookCreateRequestDto.availableCopies());
		book.setDescription(bookCreateRequestDto.description());
		book.setIsbn(bookCreateRequestDto.isbn());
		book.setPublicationYear(bookCreateRequestDto.publicationYear());

		//save book entity
		Book savedBook = bookRepository.save(book);

		//map to DTO and return
		return Optional.of(entityMapper.toFilteredBookDto(savedBook));
	}

	@Transactional
	public void deleteBook(Long bookId) {

		if (!bookRepository.existsById(bookId)) {
			throw new ResourceNotFoundException("Book not found with ID: " + bookId);
		}

		// Check for active borrow records
		if (borrowRecordRepository.existsByBookIdAndStatusIn(bookId, List.of(BorrowRecordStatus.BORROWED, BorrowRecordStatus.OVERDUE))) {
			throw new BusinessRuleViolationException("Cannot delete book with active borrow records. Book ID: " + bookId);
		}

		borrowRecordRepository.deleteAllByBookId(bookId);

		// Delete the book
		bookRepository.deleteById(bookId);
	}

	public FilteredBookDto updateBook(Long bookId, BookCreateRequestDto bookCreateRequestDto) {
		Book book = bookRepository.findById(bookId)
				.orElseThrow(() -> new ResourceNotFoundException("Book not found with ID: " + bookId));

		//get Author and Category references
		Author author = entityManager.getReference(Author.class, bookCreateRequestDto.authorId());
		Category category = entityManager.getReference(Category.class, bookCreateRequestDto.categoryId());

		if (bookRepository.existsByIsbnAndIdNot(bookCreateRequestDto.isbn(), bookId)) {
			throw new ResourceAlreadyExistsException("Book with ISBN already exists: " + bookCreateRequestDto.isbn());
		}

		//update book entity
		book.setTitle(bookCreateRequestDto.title());
		book.setAuthor(author);
		book.setCategory(category);
		book.setTotalCopies(bookCreateRequestDto.totalCopies());
		book.setAvailableCopies(bookCreateRequestDto.availableCopies());
		book.setDescription(bookCreateRequestDto.description());
		book.setIsbn(bookCreateRequestDto.isbn());
		book.setPublicationYear(bookCreateRequestDto.publicationYear());

		//save updated book entity
		Book updatedBook = bookRepository.save(book);

		//map to DTO and return
		return entityMapper.toFilteredBookDto(updatedBook);
	}

	public void decreaseAvailableCopies(Long bookId) {
		Book book = bookRepository.findById(bookId)
				.orElseThrow(() -> new ResourceNotFoundException("Book not found with ID: " + bookId));
				
		book.setAvailableCopies(book.getAvailableCopies() - 1);
		bookRepository.save(book);
	}

	public void increaseAvailableCopies(Long bookId) {
		Book book = bookRepository.findById(bookId)
				.orElseThrow(() -> new ResourceNotFoundException("Book not found with ID: " + bookId));
				
		book.setAvailableCopies(book.getAvailableCopies() + 1);
		bookRepository.save(book);
	}
}
