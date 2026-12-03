package com.example.library.dto;

import com.example.library.model.Book;

public record BookOutputDto(
        Long id,
        String isbn,
        String title,
        String author,
        int publicationYear,
        int pages
) {
    public static BookOutputDto toBookDTO(Book book){
        return new BookOutputDto(
                book.id(),
                book.isbn(),
                book.title(),
                book.author(),
                book.publicationYear(),
                book.pages()
        );
    }
}
