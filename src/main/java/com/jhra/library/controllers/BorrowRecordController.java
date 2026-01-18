package com.jhra.library.controllers;

import java.security.Principal;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jhra.library.dtos.BorrowRecord.BorrowRequestDto;
import com.jhra.library.dtos.BorrowRecord.BorrowResponeDto;
import com.jhra.library.dtos.BorrowRecord.ReturnRequestDto;
import com.jhra.library.exceptions.BusinessRuleViolationException;
import com.jhra.library.services.BorrowRecordService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;

@RequiredArgsConstructor
@RequestMapping("/api/")
@RestController
public class BorrowRecordController {

	private final BorrowRecordService borrowRecordService;

	@PostMapping("borrow")
	public ResponseEntity<BorrowResponeDto> borrowBook(@Valid @RequestBody BorrowRequestDto borrowRequestDto,
			Principal principal) {

		String userEmail = principal.getName();

		BorrowResponeDto borrowResponeDto = borrowRecordService.borrowBook(borrowRequestDto, userEmail).orElseThrow(
				() -> new BusinessRuleViolationException("Failed to create borrow record"));

		return ResponseEntity.status(201).body(borrowResponeDto);
	}

	@PostMapping("return")
	public ResponseEntity<BorrowResponeDto> returnBook(@Valid @RequestBody ReturnRequestDto returnRequestDto,
			Principal principal) {

		String userEmail = principal.getName();

		BorrowResponeDto borrowResponeDto = borrowRecordService.returnBook(returnRequestDto, userEmail)
				.orElseThrow(() -> new BusinessRuleViolationException("Failed to return borrow record"));
		return ResponseEntity.status(201).body(borrowResponeDto);
	}
}
