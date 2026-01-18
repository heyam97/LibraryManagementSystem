package com.jhra.library.controllers;

import com.jhra.library.dtos.Author.AuthorSummaryDto;
import com.jhra.library.dtos.Author.CreateAuthorDto;
import com.jhra.library.dtos.Author.UpdateAuthorDto;
import com.jhra.library.services.AuthorService;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;



@RequiredArgsConstructor
@RestController
@RequestMapping("/api/authors")
public class AuthorController {

private final AuthorService authorService;

    @PostMapping
    public ResponseEntity<AuthorSummaryDto> createAuthor(@RequestBody CreateAuthorDto dto) {
        AuthorSummaryDto createdAuthor = authorService.createAuthor(dto);
        return new ResponseEntity<>(createdAuthor, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AuthorSummaryDto> updateAuthor(
            @PathVariable("id") Long authorId,
            @RequestBody UpdateAuthorDto dto) {

        AuthorSummaryDto updatedAuthor = authorService.updateAuthor(authorId, dto);
        return ResponseEntity.ok(updatedAuthor);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAuthor(@PathVariable("id") Long authorId) {
        authorService.deleteAuthor(authorId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<Page<AuthorSummaryDto>> getAllAuthors(@PageableDefault Pageable pageable) {
        Page<AuthorSummaryDto> authors = authorService.getAllAuthors(pageable);
        return ResponseEntity.ok(authors);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AuthorSummaryDto> getAuthorById(@PathVariable("id") Long authorId) {
        AuthorSummaryDto author = authorService.getAuthorById(authorId);
        return ResponseEntity.ok(author);
    }

}
