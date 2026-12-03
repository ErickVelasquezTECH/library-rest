package com.example.library.service;

import com.example.library.exception.DuplicateIsbnException;
import com.example.library.model.Book;
import com.example.library.repository.BookRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    /**
     * Devuelve los libros cuyo autor y título contienen los textos indicados,
     * sin distinguir mayúsculas. Un filtro null no se aplica.
     */
    public List<Book> search(String author, String title) {
        return bookRepository.search(author, title);
    }

    public Optional<Book> findById(long id) {
        return bookRepository.findById(id);
    }

    /**
     * Crea un libro con los datos indicados. El id de {@code data} se ignora
     * y se asigna uno nuevo.
     *
     * @throws DuplicateIsbnException si ya existe un libro con ese ISBN
     */
    @Transactional
    public Book create(Book data) {
        if (bookRepository.isbnInUse(data.isbn(), null)) {
            throw new DuplicateIsbnException(data.isbn());
        }
        try {
            long id = bookRepository.insert(data);
            return withId(id, data);
        } catch (DuplicateKeyException e) {
            throw new DuplicateIsbnException(data.isbn());
        }
    }

    /**
     * Sustituye los datos del libro. El id de {@code data} se ignora.
     * Devuelve Optional.empty() si el libro no existe.
     *
     * @throws DuplicateIsbnException si el ISBN pertenece a otro libro
     */
    @Transactional
    public Optional<Book> update(long id, Book data) {
        if (!bookRepository.existsById(id)) {
            return Optional.empty();
        }
        if (bookRepository.isbnInUse(data.isbn(), id)) {
            throw new DuplicateIsbnException(data.isbn());
        }
        try {
            bookRepository.update(id, data);
            return Optional.of(withId(id, data));
        } catch (DuplicateKeyException e) {
            throw new DuplicateIsbnException(data.isbn());
        }
    }

    /**
     * Devuelve true si el libro existía y se ha eliminado.
     */
    @Transactional
    public boolean delete(long id) {
        return bookRepository.deleteById(id);
    }

    private static Book withId(long id, Book data) {
        return new Book(id, data.isbn(), data.title(), data.author(), data.publicationYear(), data.pages());
    }
}
