package com.example.library.model;

/**
 * Libro del catálogo. Al crear o actualizar, el id que llega al servicio se ignora.
 */
public record Book(
        Long id,
        String isbn,
        String title,
        String author,
        int publicationYear,
        int pages
) {
}
