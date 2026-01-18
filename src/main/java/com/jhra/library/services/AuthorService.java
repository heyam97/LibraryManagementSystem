package com.jhra.library.services;



import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.jhra.library.dtos.Author.AuthorSummaryDto;
import com.jhra.library.dtos.Author.CreateAuthorDto;
import com.jhra.library.dtos.Author.UpdateAuthorDto;

public interface AuthorService {

  public AuthorSummaryDto createAuthor(CreateAuthorDto createAuthorDto);

  public AuthorSummaryDto updateAuthor(Long authorId, UpdateAuthorDto dto);

  public void deleteAuthor(Long authorId);

  public Page<AuthorSummaryDto> getAllAuthors(Pageable pageable);

  public AuthorSummaryDto getAuthorById(Long authorId);
  
}
