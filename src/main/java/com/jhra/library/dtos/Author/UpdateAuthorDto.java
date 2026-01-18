package com.jhra.library.dtos.Author;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UpdateAuthorDto {

	@NotBlank(message = "Category name is required")
	@Size(min = 2, max = 255, message = "Category name must be between 2 and 255 characters")
	private String name;
}
