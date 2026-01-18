package com.jhra.library.dtos.User;

import com.jhra.library.security.Enums.UserRole;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UserSummaryWithStatusDto {
  private Long id;
  private String username;
  private String email;
  private String phone;
  private UserRole role;
  private Boolean active;
}
