package com.jhra.library.dtos.Category;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateCategoryDto {
    @NotBlank(message = "Category name is required")
    @Size(min = 2, max = 255,message = "Category name must be between 2 and 255 characters")
    private String name ;

}
