package com.jhra.library.services;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;

import com.jhra.library.dtos.BorrowRecord.BorrowRecordDto;
import com.jhra.library.dtos.BorrowRecord.BorrowRequestDto;
import com.jhra.library.dtos.BorrowRecord.BorrowResponeDto;
import com.jhra.library.dtos.BorrowRecord.ReturnRequestDto;

public interface BorrowRecordService {

  public Optional<BorrowResponeDto> borrowBook(BorrowRequestDto borrowRequestDto, String userEmail);

  public Optional<BorrowResponeDto> returnBook(ReturnRequestDto returnRequestDto, String userEmail);

  public boolean hasActiveBorrowRecordsForBook(Long BookId);

  public Page<BorrowResponeDto> getBorrowHistoryByUserEmail(
		String email,
		Pageable pageable
	);

  public Page<BorrowResponeDto> getCurrentBorrowsByUserEmail(
      String email, Pageable pageable);

  // Runs daily at 5 AM
  @Scheduled(cron = "0 0 5 * * ?")
  public void markOverDueBorrows();

  public Page<BorrowRecordDto> getAllBorrowRecords(Pageable pageable);

  public Page<BorrowRecordDto> getAllOverDueBorrowRecords(Pageable pageable);

}
