package com.jhra.library.controllers;

import java.security.Principal;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jhra.library.dtos.BorrowRecord.BorrowResponeDto;
import com.jhra.library.services.BorrowRecordService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/member/")
public class MemberController {
  
  private final BorrowRecordService borrowRecordService;


  @GetMapping("current")
	public ResponseEntity<Page<BorrowResponeDto>> getCurrentPaged(
			Principal principal,
			Pageable pageable
	) {
		return ResponseEntity.ok(
				borrowRecordService.getCurrentBorrowsByUserEmail(principal.getName(), pageable)
		);
	}

  @GetMapping("history")
	public ResponseEntity<Page<BorrowResponeDto>> getHistoryPaged(
			Principal principal,
			Pageable pageable
	) {
		return ResponseEntity.ok(
				borrowRecordService.getBorrowHistoryByUserEmail(
						principal.getName(),
						pageable
				)
		);
	}


}
