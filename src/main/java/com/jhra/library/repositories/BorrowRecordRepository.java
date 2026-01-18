package com.jhra.library.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.jhra.library.entities.Book;
import com.jhra.library.entities.BorrowRecord;
import com.jhra.library.enums.BorrowRecordStatus;
import com.jhra.library.security.Entities.UserAccount;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long> {

	List<BorrowRecord> findByUser(UserAccount user);

	List<BorrowRecord> findByStatus(BorrowRecordStatus status);

	Page<BorrowRecord> findByStatus(BorrowRecordStatus status, Pageable pageable);

	// -----------------------------
	boolean existsByBookIdAndStatus(Long bookId, BorrowRecordStatus status);

	List<BorrowRecord> findByStatusAndDueDateBefore(BorrowRecordStatus status, LocalDate date);

	boolean existsByUserIdAndStatus(Long userId, BorrowRecordStatus status);

	boolean existsByUserIdAndStatusAndDueDateBefore(
			Long userId,
			BorrowRecordStatus status,
			LocalDate date);

	boolean existsByUserIdAndBookIdAndStatusIn(
			Long userId,
			Long bookId,
			Collection<BorrowRecordStatus> statuses);

	long countByUserIdAndStatusIn(
			Long userId,
			Collection<BorrowRecordStatus> statuses);
	
	boolean existsByBookIdAndStatusIn(
			Long bookId,
			Collection<BorrowRecordStatus> statuses);

	// -----------------------------
	Optional<BorrowRecord> findByUserAndBookAndStatus(UserAccount user, Book book, BorrowRecordStatus status);

	boolean existsByUserAndBookAndStatus(UserAccount user, Book book, BorrowRecordStatus status);

	List<BorrowRecord> findByUserOrderByBorrowDateDesc(UserAccount user);

	Page<BorrowRecord> findByUserId(Long userId, Pageable pageable);
	
	Page<BorrowRecord> findByUserIdAndStatusIn(Long userId, Collection<BorrowRecordStatus> statuses, Pageable pageable);

	void deleteAllByBookId(Long bookId);

	long count();
	long countByStatus(BorrowRecordStatus status);
}
