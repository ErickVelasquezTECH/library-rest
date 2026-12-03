package com.example.library.repository;

import com.example.library.model.Book;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class BookRepository {

    private static final RowMapper<Book> BOOK_MAPPER = (rs, rowNum) -> new Book(
            rs.getLong("id"),
            rs.getString("isbn"),
            rs.getString("title"),
            rs.getString("author"),
            rs.getInt("publication_year"),
            rs.getInt("pages"));

    private final JdbcClient jdbc;

    public BookRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Busca por fragmentos de autor y título. Un filtro null no se aplica.
     */
    public List<Book> search(String author, String title) {
        return jdbc.sql("""
                        SELECT * FROM book
                        WHERE (:author IS NULL OR LOWER(author) LIKE CONCAT('%', LOWER(:author), '%'))
                          AND (:title IS NULL OR LOWER(title) LIKE CONCAT('%', LOWER(:title), '%'))
                        ORDER BY id""")
                .param("author", author)
                .param("title", title)
                .query(BOOK_MAPPER)
                .list();
    }

    public Optional<Book> findById(long id) {
        return jdbc.sql("SELECT * FROM book WHERE id = :id")
                .param("id", id)
                .query(BOOK_MAPPER)
                .optional();
    }

    public boolean existsById(long id) {
        return jdbc.sql("SELECT COUNT(*) FROM book WHERE id = :id")
                .param("id", id)
                .query(Long.class)
                .single() > 0;
    }

    /**
     * Indica si hay algún libro con ese ISBN distinto de {@code excludedId} (puede ser null).
     */
    public boolean isbnInUse(String isbn, Long excludedId) {
        return jdbc.sql("SELECT COUNT(*) FROM book WHERE isbn = :isbn AND (:excludedId IS NULL OR id <> :excludedId)")
                .param("isbn", isbn)
                .param("excludedId", excludedId)
                .query(Long.class)
                .single() > 0;
    }

    /**
     * Inserta el libro (su id se ignora) y devuelve el id generado.
     */
    public long insert(Book book) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.sql("""
                        INSERT INTO book (isbn, title, author, publication_year, pages)
                        VALUES (:isbn, :title, :author, :publicationYear, :pages)""")
                .param("isbn", book.isbn())
                .param("title", book.title())
                .param("author", book.author())
                .param("publicationYear", book.publicationYear())
                .param("pages", book.pages())
                .update(keyHolder);
        return keyHolder.getKey().longValue();
    }

    /**
     * Actualiza el libro con el id indicado. Devuelve true si existía.
     */
    public boolean update(long id, Book book) {
        return jdbc.sql("""
                        UPDATE book
                        SET isbn = :isbn, title = :title, author = :author,
                            publication_year = :publicationYear, pages = :pages
                        WHERE id = :id""")
                .param("id", id)
                .param("isbn", book.isbn())
                .param("title", book.title())
                .param("author", book.author())
                .param("publicationYear", book.publicationYear())
                .param("pages", book.pages())
                .update() > 0;
    }

    public boolean deleteById(long id) {
        return jdbc.sql("DELETE FROM book WHERE id = :id")
                .param("id", id)
                .update() > 0;
    }
}
