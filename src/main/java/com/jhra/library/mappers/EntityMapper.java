package com.jhra.library.mappers;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.jhra.library.dtos.Author.AuthorSummaryDto;
import com.jhra.library.dtos.Book.FilteredBookDto;
import com.jhra.library.dtos.BorrowRecord.BorrowRecordDto;
import com.jhra.library.dtos.BorrowRecord.BorrowResponeDto;
import com.jhra.library.dtos.Category.CategorySummaryDto;
import com.jhra.library.dtos.User.UserSummaryDto;
import com.jhra.library.dtos.User.UserSummaryWithStatusDto;
import com.jhra.library.entities.Author;
import com.jhra.library.entities.Book;
import com.jhra.library.entities.BorrowRecord;
import com.jhra.library.entities.Category;
import com.jhra.library.security.Entities.UserAccount;

@Mapper(componentModel = "spring")
public interface EntityMapper {

    @Mapping(target = "available", expression = "java(book.getAvailableCopies() > 0)")
    FilteredBookDto toFilteredBookDto(Book book);


    List<FilteredBookDto> toFilteredBookDtoList(List<Book> books);

    AuthorSummaryDto toAuthorSummaryDto(Author author);

    CategorySummaryDto toCategorySummaryDto(Category category);

    UserSummaryDto toUserSummaryDto(UserAccount user);
    UserSummaryWithStatusDto toUserSummaryWithStatusDto(UserAccount user);

    @Mapping(target = "bookId", source = "book.id")
    BorrowResponeDto toBorrowResponseDto(BorrowRecord borrowRecord);
    BorrowRecordDto toBorrowRecordDto(BorrowRecord borrowRecord);
}
