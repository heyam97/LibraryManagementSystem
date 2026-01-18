package com.jhra.library.security.Services;

import java.util.Optional;

import org.apache.coyote.BadRequestException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.jhra.library.dtos.User.UserSummaryDto;
import com.jhra.library.dtos.User.UserSummaryWithStatusDto;
import com.jhra.library.exceptions.ResourceAlreadyExistsException;
import com.jhra.library.exceptions.ResourceNotFoundException;
import com.jhra.library.mappers.EntityMapper;
import com.jhra.library.security.Dtos.RegisterByAdminDto;
import com.jhra.library.security.Dtos.RegisterRequestDto;
import com.jhra.library.security.Entities.UserAccount;
import com.jhra.library.security.Repositories.UserAccountRepository;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class UserAccountService {

  private final UserAccountRepository userAccountRepository;
  private final PasswordEncoder passwordEncoder;
  private final EntityMapper entityMapper;

  public Optional<UserSummaryDto> registerUserAccount(RegisterRequestDto registerRequestDto) throws BadRequestException {

    // check if email already exists
    if (emailExists(registerRequestDto.email())) {
      throw new ResourceAlreadyExistsException("Email already in use: " + registerRequestDto.email());
    }

    // check if phone number already exists
    if (phoneExists(registerRequestDto.phone())) {
      throw new ResourceAlreadyExistsException("Phone number already in use: " + registerRequestDto.phone());
    }

    // create new user account
    UserAccount newUser = new UserAccount();
    newUser.setEmail(registerRequestDto.email());
    newUser.setPassword(
      passwordEncoder.encode(
        registerRequestDto.password()));
    newUser.setPhone(registerRequestDto.phone());
    newUser.setUsername(registerRequestDto.username());

    // save user account
    UserAccount createdUser = userAccountRepository.save(newUser);

    // map to UserSummaryDto and return
    return Optional.of(
      entityMapper.toUserSummaryDto(createdUser));
  }

  //TODO: remove duplicate code, think of having helper method to reduce code duplication
  public Optional<UserSummaryDto> registerUserByAdmin(RegisterByAdminDto registerByAdminDto) {

    // check if email already exists
    if (emailExists(registerByAdminDto.email())) {
      throw new ResourceAlreadyExistsException("Email already in use: " + registerByAdminDto.email());
    }

    // check if phone number already exists
    if (phoneExists(registerByAdminDto.phone())) {
      throw new ResourceAlreadyExistsException("Phone number already in use: " + registerByAdminDto.phone());
      
    }

    // create new user account
    UserAccount newUser = new UserAccount();
    newUser.setEmail(registerByAdminDto.email());
    newUser.setPassword(
      passwordEncoder.encode(
        registerByAdminDto.password()));
    newUser.setPhone(registerByAdminDto.phone());
    newUser.setUsername(registerByAdminDto.username());
    newUser.setRole(registerByAdminDto.role());

    // save user account
    UserAccount createdUser = userAccountRepository.save(newUser);

    // map to UserSummaryDto and return
    return Optional.of(
      entityMapper.toUserSummaryDto(createdUser));
  }

  public Optional<UserSummaryWithStatusDto> deactivateUser(Long userId) {

    UserAccount user = userAccountRepository.findById(userId)
      .orElseThrow(() -> new ResourceNotFoundException("User with ID " + userId + " not found"));

    user.setActive(false);

    UserAccount updatedUser = userAccountRepository.save(user);

    return Optional.of(entityMapper.toUserSummaryWithStatusDto(updatedUser));
  }

  public Optional<UserSummaryDto> getUserByEmail(String email) {
    return userAccountRepository.findByEmailIgnoreCase(email)
      .map(entityMapper::toUserSummaryDto);
  }

  private boolean emailExists(String email) {
    return userAccountRepository.existsByEmailIgnoreCase(email);
  }

  private boolean phoneExists(String phone) {
    return userAccountRepository.existsByPhone(phone);
  }

}
