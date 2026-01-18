package com.jhra.library.controllers;

import java.util.HashSet;
import java.util.Set;

import org.apache.coyote.BadRequestException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jhra.library.dtos.User.UserSummaryDto;
import com.jhra.library.exceptions.BusinessRuleViolationException;
import com.jhra.library.security.Dtos.AuthResponseDto;
import com.jhra.library.security.Dtos.LoginRequestDto;
import com.jhra.library.security.Dtos.RegisterRequestDto;
import com.jhra.library.security.Services.JwtService;
import com.jhra.library.security.Services.LibraryUserDetailsService;
import com.jhra.library.security.Services.UserAccountService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/auth")
public class AuthController {

  private final LibraryUserDetailsService userDetailsService;
  private final AuthenticationManager authenticationManager;
  private final JwtService jwtService;
  private final UserAccountService userAccountService;

  @PostMapping("/register")
  public ResponseEntity<UserSummaryDto> createUser(@Valid @RequestBody RegisterRequestDto registerRequestDto) {
    
    UserSummaryDto userSummaryDto;
    try {
      userSummaryDto = userAccountService
          .registerUserAccount(registerRequestDto)
          .orElseThrow(() -> new BusinessRuleViolationException("User registration failed"));
    } catch (BadRequestException e) {
      return ResponseEntity.badRequest().build();
    }

    return ResponseEntity.status(201).body(userSummaryDto);
  }

  @PostMapping("/login")
  public ResponseEntity<AuthResponseDto> login(@Valid @RequestBody LoginRequestDto loginRequestDto) {
    authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(
            loginRequestDto.email(),
            loginRequestDto.password()));
        UserDetails userDetails = userDetailsService.loadUserByUsername(loginRequestDto.email());
        Set<String> roles =  new HashSet<>();
        userDetails.getAuthorities().forEach((auth) -> {
          roles.add(auth.getAuthority());
        });
        String token = jwtService.generateToken(userDetails.getUsername(), roles);
    
    return ResponseEntity.ok(new AuthResponseDto(token, "Bearer"));
  }

}
