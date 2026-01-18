package com.jhra.library.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.jhra.library.entities.Book;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {



	// @Query("""
	// SELECT b FROM Book b
	// WHERE (:title IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :title, '%')))
	// AND (:authorId IS NULL OR b.author.id = :authorId)
	// AND (:categoryId IS NULL OR b.category.id = :categoryId)
	// """)
	// List<Book> searchBooks(String title, Long authorId, Long categoryId);
	@Query("""
          SELECT b FROM Book b
          WHERE (:title IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :title, '%')))
          AND (:authorId IS NULL OR b.author.id = :authorId)
          AND (:categoryId IS NULL OR b.category.id = :categoryId)
          """)
	Page<Book> searchBooks(String title, Long authorId, Long categoryId, Pageable pageable);

	boolean existsByCategoryId(Long categoryId);
	boolean existsByIsbn(String isbn);

	boolean existsByIsbnAndIdNot(String isbn, Long id);

	long count();
}