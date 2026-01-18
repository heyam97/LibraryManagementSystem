package com.jhra.library.dtos.BorrowRecord;


import java.time.LocalDate;

import com.jhra.library.dtos.Book.FilteredBookDto;
import com.jhra.library.dtos.User.UserSummaryDto;
import com.jhra.library.enums.BorrowRecordStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class BorrowRecordDto {
  Long id;
  UserSummaryDto user;
  FilteredBookDto book;
  LocalDate borrowDate;
  LocalDate dueDate;
  LocalDate returnDate;
  BorrowRecordStatus status;
}
