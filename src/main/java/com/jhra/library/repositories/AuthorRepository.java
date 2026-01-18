package com.jhra.library.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.jhra.library.entities.Author;

@Repository
public interface AuthorRepository extends JpaRepository<Author, Long>{

    boolean existsByNameIgnoreCase(String name);

    @Query("SELECT COUNT(b) FROM Book b WHERE b.author.id = :authorId")
    int countBooksByAuthorId(Long authorId);
}
