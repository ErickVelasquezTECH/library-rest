package com.example.library.controller;

import com.example.library.dto.BookInputDto;
import com.example.library.dto.BookOutputDto;
import com.example.library.model.Book;
import com.example.library.service.BookService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import javax.swing.text.html.parser.Entity;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public List<BookOutputDto> findAll(
            @RequestParam(name ="author",required = false) String tittle,
            @RequestParam(name="title",required = false) String author
    ) {
        return bookService.search(tittle, author)
                .stream()
                .map(BookOutputDto::toBookDTO)
                .toList();
    };

    @GetMapping("/{id}")
    public ResponseEntity<BookOutputDto> findById(
            @PathVariable  Long id
    ){
        return bookService.findById(id)
                .map(b-> ResponseEntity.ok(BookOutputDto.toBookDTO(b))) //200
                .orElse(ResponseEntity.notFound().build()); //404
    };

    @PostMapping
    public ResponseEntity<Void> create(
        @Valid @RequestBody BookInputDto bookInputDto //400
    ){
        Book create=bookService.create(BookInputDto.toBook(bookInputDto));
        URI location= ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(create.id())
                .toUri();

        return ResponseEntity.created(location).build(); //201
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> update(
        @PathVariable Long id,
        @Valid @RequestBody BookInputDto bookInputDto
    ){
        return bookService.update(id, BookInputDto.toBook(bookInputDto))
                .isPresent()
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();

    }

    @DeleteMapping("/{id}")
    public void delete(
        @PathVariable Long id
    ){
        bookService.delete(id);
    }








}
