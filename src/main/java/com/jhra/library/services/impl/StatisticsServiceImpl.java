package com.jhra.library.services.impl;

import org.springframework.stereotype.Service;

import com.jhra.library.dtos.statistics.AdminStatisticsDto;
import com.jhra.library.enums.BorrowRecordStatus;
import com.jhra.library.repositories.BookRepository;
import com.jhra.library.repositories.BorrowRecordRepository;
import com.jhra.library.security.Repositories.UserAccountRepository;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class StatisticsServiceImpl {
  private final BookRepository bookRepository;
  private final UserAccountRepository userAccountRepository;
  private final BorrowRecordRepository borrowRecordRepository;

  public AdminStatisticsDto getStatistics() {

    long totalBooks = bookRepository.count();
    long totalUsers = userAccountRepository.count();
    long totalBorrowRecords = borrowRecordRepository.count();
    long overdueBorrowRecords = borrowRecordRepository.countByStatus(BorrowRecordStatus.OVERDUE);

    return new AdminStatisticsDto(
        totalBooks,
        totalUsers,
        totalBorrowRecords,
        overdueBorrowRecords);
  }
}
