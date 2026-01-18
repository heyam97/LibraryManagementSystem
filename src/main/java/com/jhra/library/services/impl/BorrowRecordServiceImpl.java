package com.jhra.library.services.impl;


import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.jhra.library.dtos.Book.FilteredBookDto;
import com.jhra.library.dtos.BorrowRecord.BorrowRecordDto;
import com.jhra.library.dtos.BorrowRecord.BorrowRequestDto;
import com.jhra.library.dtos.BorrowRecord.BorrowResponeDto;
import com.jhra.library.dtos.BorrowRecord.ReturnRequestDto;
import com.jhra.library.dtos.User.UserSummaryDto;
import com.jhra.library.entities.Book;
import com.jhra.library.entities.BorrowRecord;
import com.jhra.library.enums.BorrowRecordStatus;
import com.jhra.library.exceptions.BusinessRuleViolationException;
import com.jhra.library.exceptions.OwnershipViolationException;
import com.jhra.library.exceptions.ResourceNotFoundException;
import com.jhra.library.mappers.EntityMapper;
import com.jhra.library.repositories.BorrowRecordRepository;
import com.jhra.library.security.Entities.UserAccount;
import com.jhra.library.security.Services.UserAccountService;
import com.jhra.library.services.BorrowRecordService;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class BorrowRecordServiceImpl implements BorrowRecordService{

	private final BorrowRecordRepository borrowRecordRepository;
	private final BookServiceImpl bookService;
	private final UserAccountService userAccountService;
	private final EntityMapper entityMapper;
	private final EntityManager entityManager;

	public Optional<BorrowResponeDto> borrowBook(BorrowRequestDto borrowRequestDto, String userEmail) {

		// Get Book by ID
		FilteredBookDto bookDto = bookService.getBookById(borrowRequestDto.bookId())
				.orElseThrow(() -> new ResourceNotFoundException("Book not found with ID: " + borrowRequestDto.bookId()));

		Long bookId = bookDto.getId();
		
		// Check if there is available copies
		if (!bookDto.getAvailable()) {
			throw new BusinessRuleViolationException("No available copies for book ID: " + bookId);
		}

		// get UserAccount by email
		UserSummaryDto userDto = userAccountService.getUserByEmail(userEmail)
				.orElseThrow(() -> new BusinessRuleViolationException("User not found with email: " + userEmail));

		Long userId = userDto.getId();

		// Check User has no overdue books
		checkUserHasNoOverDueBooks(userId);

		// Verify that the user has no borrowed books past their due date.
		checkNoBorrowPastDuedate(userId);

		// Member has no active borrow record for the same book
		checkActiveBorrowForBook(bookId, userId);

		// Member has not exceeded borrowing limit (e.g., 5 books)
		checkActiveBorrowCount(userId);

		// Create BorrowRecord
		BorrowRecord borrowRecord = new BorrowRecord();
		Book book = entityManager.getReference(Book.class, bookId);
		UserAccount user = entityManager.getReference(UserAccount.class, userId);
		borrowRecord.setBook(book);
		borrowRecord.setUser(user);
		borrowRecord.setBorrowDate(LocalDate.now());
		borrowRecord.setDueDate(LocalDate.now().plusWeeks(2));
		borrowRecord.setStatus(BorrowRecordStatus.BORROWED);
		// Save BorrowRecord
		BorrowRecord savedRecord = borrowRecordRepository.save(borrowRecord);

		// Decrease available copies
		bookService.decreaseAvailableCopies(bookId);

		return Optional.of(entityMapper.toBorrowResponseDto(savedRecord));
	}


	public Optional<BorrowResponeDto> returnBook(ReturnRequestDto returnRequestDto, String userEmail) {

		// Get BorrowRecord by ID
		BorrowRecord borrowRecord = borrowRecordRepository.findById(returnRequestDto.borrowRecordId())
				.orElseThrow(() -> new ResourceNotFoundException(
						"Borrow record not found with ID: " + returnRequestDto.borrowRecordId()));
		
		// Verify that the borrow record belongs to the user
		UserSummaryDto userDto = userAccountService.getUserByEmail(userEmail)
				.orElseThrow(() -> new BusinessRuleViolationException("User not found with email: " + userEmail));
		Long userId = userDto.getId();
		if (!borrowRecord.getUser().getId().equals(userId)) {
			throw new OwnershipViolationException("Borrow record does not belong to the user.");
		}

		// If today > dueDate → status = OVERDUE_RETURNED
		if (LocalDate.now().isAfter(borrowRecord.getDueDate())) {
			borrowRecord.setStatus(BorrowRecordStatus.OVERDUE_RETURNED);
		} else {
			borrowRecord.setStatus(BorrowRecordStatus.RETURNED);
		}
		borrowRecord.setReturnDate(LocalDate.now());
		BorrowRecord savedBorrowRecord = borrowRecordRepository.save(borrowRecord);

		// Increase available copies
		bookService.increaseAvailableCopies(borrowRecord.getBook().getId());
		
		return Optional.of(entityMapper.toBorrowResponseDto(savedBorrowRecord));
	}

	public boolean hasActiveBorrowRecordsForBook(Long BookId) {
		return borrowRecordRepository.existsByBookIdAndStatus(BookId, BorrowRecordStatus.BORROWED);
	}

	public Page<BorrowResponeDto> getBorrowHistoryByUserEmail(
		String email,
		Pageable pageable
	) {

		UserSummaryDto userDto = userAccountService.getUserByEmail(email)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));

		return borrowRecordRepository
				.findByUserId(userDto.getId(), pageable)
				.map(entityMapper::toBorrowResponseDto);
	}

	public Page<BorrowResponeDto> getCurrentBorrowsByUserEmail(
		String email,Pageable pageable) {

		UserSummaryDto userDto = userAccountService.getUserByEmail(email)
			.orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));

		return borrowRecordRepository.findByUserIdAndStatusIn(userDto.getId(), List.of(BorrowRecordStatus.BORROWED, BorrowRecordStatus.OVERDUE),
			pageable).map(entityMapper::toBorrowResponseDto);
	}

	// Runs daily at 5 AM
	@Scheduled(cron = "0 0 5 * * ?")
	public void markOverDueBorrows() {
		List<BorrowRecord> overDueBorrowRecords = borrowRecordRepository
				.findByStatusAndDueDateBefore(BorrowRecordStatus.BORROWED, LocalDate.now());
		
		overDueBorrowRecords.forEach(record -> record.setStatus(BorrowRecordStatus.OVERDUE));
		borrowRecordRepository.saveAll(overDueBorrowRecords);
	}

	public Page<BorrowRecordDto> getAllBorrowRecords(Pageable pageable) {
		return borrowRecordRepository.findAll(pageable)
				.map(entityMapper::toBorrowRecordDto);
	}

	public Page<BorrowRecordDto> getAllOverDueBorrowRecords(Pageable pageable) {
		return borrowRecordRepository.findByStatus(BorrowRecordStatus.OVERDUE, pageable)
				.map(entityMapper::toBorrowRecordDto);
	}

	private void checkUserHasNoOverDueBooks(Long userId) {
		if (borrowRecordRepository.existsByUserIdAndStatus(userId, BorrowRecordStatus.OVERDUE)) {
			throw new BusinessRuleViolationException("User has overdue books and cannot borrow new ones.");
		}
	}

	private void checkNoBorrowPastDuedate(Long userId) {
		if (borrowRecordRepository.existsByUserIdAndStatusAndDueDateBefore(userId, BorrowRecordStatus.BORROWED,
				LocalDate.now())) {
			throw new BusinessRuleViolationException("User has borrowed books past their due date and cannot borrow new ones.");
		}
	}

	private void checkActiveBorrowForBook(Long bookId, Long userId) {
		if( borrowRecordRepository.existsByUserIdAndBookIdAndStatusIn(userId, bookId, List.of(BorrowRecordStatus.BORROWED))) {
			throw new BusinessRuleViolationException("User already has an active borrow record for this book.");
		}
	}

	private void checkActiveBorrowCount(Long userId) {
		long activeBorrowCount = borrowRecordRepository.countByUserIdAndStatusIn(userId, List.of(BorrowRecordStatus.BORROWED));
		if (activeBorrowCount >= 5) {
			throw new BusinessRuleViolationException("User has exceeded the borrowing limit of 5 books.");
		}
	}

}
