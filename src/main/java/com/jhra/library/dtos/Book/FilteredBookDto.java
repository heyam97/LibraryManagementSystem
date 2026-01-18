package com.jhra.library.dtos.Book;

import com.jhra.library.dtos.Author.AuthorSummaryDto;
import com.jhra.library.dtos.Category.CategorySummaryDto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class FilteredBookDto {
    private Long id;
    private String title;
    private AuthorSummaryDto author;
    private CategorySummaryDto category;
    private Short publicationYear;
    private String isbn;
    private String description;
    private Integer totalCopies;
    private Integer availableCopies;
    private Boolean available;
}
