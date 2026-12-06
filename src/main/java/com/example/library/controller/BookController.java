package com.example.library.controller;

import com.example.library.dto.BookInputDto;
import com.example.library.dto.BookOutputDto;
import com.example.library.model.Book;
import com.example.library.service.BookService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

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
            @RequestParam(name = "author", required = false) String author,
            @RequestParam(name = "title", required = false) String title

    ) {
        return bookService.search(author, title)
                .stream()
                .map(BookOutputDto::toBookDTO)
                .toList(); //200
    }


    @GetMapping("/{id}")
    public ResponseEntity<BookOutputDto> findById(
            @PathVariable (name = "id") Long id //Error 400
    ) {
        return bookService.findById(id)
                .map(b -> ResponseEntity.ok(BookOutputDto.toBookDTO(b))) //CONSULTA 200
                .orElse(ResponseEntity.notFound().build()); // ERROR 404
    }


    @PostMapping
    public ResponseEntity<Void> create(
            @Valid @RequestBody BookInputDto bookInputDto //ERROR 400
    ) {
        Book create = bookService.create(BookInputDto.toBook(bookInputDto)); // ERROR 409
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(create.id())
                .toUri();  //CREACION

        return ResponseEntity.created(location).build(); //CREACION 201
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> update(
            @PathVariable (name = "id") Long id, //ERROR 400
            @Valid @RequestBody BookInputDto bookInputDto //ERROR 400
    ) {

        return bookService.update(id, BookInputDto.toBook(bookInputDto)) //ERROR 409
                .isPresent()
                ? ResponseEntity.noContent().build() //ACTUALIZACION 204
                : ResponseEntity.notFound().build(); //ERROR 404

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable (name = "id") Long id //ERROR 400
    ) {
        return bookService.delete(id)
                ? ResponseEntity.noContent().build() //ACTUALIZACION 204
                : ResponseEntity.notFound().build(); //ERROR 404
    }

}
