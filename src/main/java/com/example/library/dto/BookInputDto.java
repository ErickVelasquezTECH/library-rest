package com.example.library.dto;

import com.example.library.model.Book;
import jakarta.validation.constraints.*;

public record BookInputDto(
        @NotBlank(message = "ISBN is required")
        @Pattern(regexp = "[0-9]{13}", message = "ISBN must contain exactly 13 digits")
        String isbn,
        @NotBlank(message = "Title is required")
        @Size(max = 200, message = "Title must not exceed 200 characters")
        String title,
        @NotBlank(message = "Author is required")
        @Size(max =100, message = "Author must not exceed 100 characters")
        String author,
        @NotNull(message = "Publication Year is required")
        @Min(value = 1450, message = "Publication year must be at least 1450")
        @Max(value = 2100, message = "Plublication year must not exceed 2100")
        Integer publicationYear,
        @NotNull(message = "Pages is required")
        @Positive (message = "Pages must be greater than 0")
        Integer pages
) {
    public static Book toBook(BookInputDto bookInputDto){
        return new Book(
                null,
                bookInputDto.isbn,
                bookInputDto.title,
                bookInputDto.author,
                bookInputDto.publicationYear,
                bookInputDto.pages
        );
    }

}
