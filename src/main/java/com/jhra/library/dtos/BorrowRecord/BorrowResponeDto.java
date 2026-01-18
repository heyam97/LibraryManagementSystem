package com.jhra.library.dtos.BorrowRecord;

import java.time.LocalDate;

import com.jhra.library.enums.BorrowRecordStatus;

public record BorrowResponeDto(
  Long id,
  Long bookId,
  LocalDate borrowDate,
  LocalDate dueDate,
  BorrowRecordStatus status
) {
}
