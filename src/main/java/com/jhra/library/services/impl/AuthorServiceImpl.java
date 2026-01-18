package com.jhra.library.services.impl;

import com.jhra.library.dtos.Author.AuthorSummaryDto;
import com.jhra.library.dtos.Author.CreateAuthorDto;
import com.jhra.library.dtos.Author.UpdateAuthorDto;
import com.jhra.library.entities.Author;
import com.jhra.library.exceptions.BusinessRuleViolationException;
import com.jhra.library.exceptions.ResourceAlreadyExistsException;
import com.jhra.library.mappers.EntityMapper;
import com.jhra.library.repositories.AuthorRepository;
import com.jhra.library.services.AuthorService;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;



@RequiredArgsConstructor
@Service
public class AuthorServiceImpl implements AuthorService{
    private final AuthorRepository authorRepository;
    private final EntityMapper entityMapper;


    public AuthorSummaryDto createAuthor(CreateAuthorDto createAuthorDto) {
        if (authorRepository.existsByNameIgnoreCase(createAuthorDto.getName())) {
            throw new ResourceAlreadyExistsException("Author name already exists" + createAuthorDto.getName());
        }

        Author author = new Author();
        author.setName(createAuthorDto.getName());

        Author savedAuthor = authorRepository.save(author);
        return entityMapper.toAuthorSummaryDto(savedAuthor);
    }

    public AuthorSummaryDto updateAuthor(Long authorId, UpdateAuthorDto dto) {
        Author author = authorRepository.findById(authorId)
                .orElseThrow(() -> new ResourceAlreadyExistsException("Author not found"));

        if (dto.getName() != null && !dto.getName().isEmpty()) {
            author.setName(dto.getName());
        }

        Author updatedAuthor = authorRepository.save(author);
        return entityMapper.toAuthorSummaryDto(updatedAuthor);
    }


    public void deleteAuthor(Long authorId) {
        Author author = authorRepository.findById(authorId)
                .orElseThrow(() -> new ResourceAlreadyExistsException("Author not found"));

        if (authorRepository.countBooksByAuthorId(authorId) > 0) {
            throw new BusinessRuleViolationException("Cannot delete author with existing books");
        }

        authorRepository.delete(author);
    }
    public Page<AuthorSummaryDto> getAllAuthors(Pageable pageable) {
        return authorRepository.findAll(pageable)
                .map(entityMapper::toAuthorSummaryDto);
    }


    public AuthorSummaryDto getAuthorById(Long authorId) {
        Author author = authorRepository.findById(authorId)
                .orElseThrow(() -> new ResourceAlreadyExistsException("Author not found"));

        return entityMapper.toAuthorSummaryDto(author);
    }
}
