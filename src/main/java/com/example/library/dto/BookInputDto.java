package com.example.library.dto;

import com.example.library.model.Book;
import jakarta.validation.constraints.*;

public record BookInputDto(
        @NotBlank
        String isbn,
        @NotBlank
        String title,
        @NotBlank
        String author,
        @NotNull
        @Min(-2000) @Max(2050)
        int publicationYear,
        @NotNull
        @Positive @Max(10000)
        int pages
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
