package com.jhra.library.dtos.Book;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record BookCreateRequestDto(
        @NotBlank
        String title,
        @Min(1)
        Long authorId,
        @Min(1)
        Long categoryId,
        @Min(1000)
        Short publicationYear,
        @Pattern(regexp = "^(\\d{10}|\\d{13})$", message = "ISBN must be either 10 or 13 digits")
        String isbn,

        @Size(max = 1000, message = "Description must not exceed 1000 characters")
        String description,
        @Min(0)
        Integer totalCopies,
        @Min(0)
        Integer availableCopies
) {

}
