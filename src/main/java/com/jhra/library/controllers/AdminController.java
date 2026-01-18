package com.jhra.library.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jhra.library.dtos.User.UserSummaryDto;
import com.jhra.library.dtos.User.UserSummaryWithStatusDto;
import com.jhra.library.dtos.statistics.AdminStatisticsDto;
import com.jhra.library.exceptions.BusinessRuleViolationException;
import com.jhra.library.security.Dtos.RegisterByAdminDto;
import com.jhra.library.security.Services.UserAccountService;
import com.jhra.library.services.impl.StatisticsServiceImpl;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.GetMapping;




@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/")
public class AdminController {
  
  private final UserAccountService userAccountService;
  private final StatisticsServiceImpl statisticsServiceImpl;

  @PostMapping("users")
  public ResponseEntity<UserSummaryDto> createUser(@Valid @RequestBody RegisterByAdminDto registerByAdminDto) {
    
    UserSummaryDto userSummaryDto;
    
    userSummaryDto = userAccountService
        .registerUserByAdmin(registerByAdminDto)
        .orElseThrow(() -> new BusinessRuleViolationException("User registration by admin failed"));
    
    return ResponseEntity.status(201).body(userSummaryDto);
  }

  @PutMapping("users/{id}/deactivate")
  public ResponseEntity<UserSummaryWithStatusDto> deactivateUser(@PathVariable Long id) {

    UserSummaryWithStatusDto userSummaryWithStatusDto = userAccountService.deactivateUser(id)
        .orElseThrow(() -> new BusinessRuleViolationException("Failed to deactivate user with ID: " + id));

    return ResponseEntity.ok(userSummaryWithStatusDto);
  }


  @GetMapping("/statistics")
  public AdminStatisticsDto getStatistics() {
      return statisticsServiceImpl.getStatistics();
  }

}
