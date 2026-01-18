package com.jhra.library.controllers;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jhra.library.dtos.BorrowRecord.BorrowRecordDto;
import com.jhra.library.services.BorrowRecordService;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;



@RequiredArgsConstructor
@RestController
@RequestMapping("/api/librarian")
public class LibrarianController {

  private final BorrowRecordService borrowRecordService;

  @GetMapping("/borrowings")
  public ResponseEntity<Page<BorrowRecordDto>> getAllBorrowRecords(@PageableDefault Pageable pageable) {
    
    Page<BorrowRecordDto> borrowRecords = borrowRecordService.getAllBorrowRecords(pageable);

    return ResponseEntity.ok(borrowRecords);
  }

  @GetMapping("/borrowings/overdue")
  public ResponseEntity<Page<BorrowRecordDto>> getAllOverDueBorrowRecords(@PageableDefault Pageable pageable) {
    
    Page<BorrowRecordDto> overdueBorrowRecords = borrowRecordService.getAllOverDueBorrowRecords(pageable);

    return ResponseEntity.ok(overdueBorrowRecords);
  }
  
}
