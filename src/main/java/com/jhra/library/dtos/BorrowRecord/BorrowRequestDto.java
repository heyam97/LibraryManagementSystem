package com.jhra.library.dtos.BorrowRecord;

import jakarta.validation.constraints.Min;

public record BorrowRequestDto(
  @Min(1)
  Long bookId
) {
  
}
