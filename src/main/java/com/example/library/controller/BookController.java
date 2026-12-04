package com.example.library.controller;

import com.example.library.dto.BookInputDto;
import com.example.library.dto.BookOutputDto;
import com.example.library.service.BookService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
                .map(b-> ResponseEntity.ok(BookOutputDto.toBookDTO(b)))
                .orElse(ResponseEntity.notFound().build());
    };

    @PostMapping
    public void create(
        @Valid @RequestBody BookInputDto bookInputDto
    ){
        bookService.create(BookInputDto.toBook(bookInputDto));
    }

    @PutMapping("/{id}")
    public void update(
        @PathVariable Long id,
        @Valid @RequestBody BookInputDto bookInputDto
    ){
        bookService.update(id, BookInputDto.toBook(bookInputDto));
    }

    @DeleteMapping("/{id}")
    public void delete(
        @PathVariable Long id
    ){
        bookService.delete(id);
    }








}
