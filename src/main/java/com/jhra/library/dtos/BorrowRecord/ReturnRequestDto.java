package com.jhra.library.dtos.BorrowRecord;

import jakarta.validation.constraints.Min;

public record ReturnRequestDto(
    @Min(1)
    Long borrowRecordId) {

}
