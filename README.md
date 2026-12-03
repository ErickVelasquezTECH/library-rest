> **Nota:** en este proyecto los servicios reciben objetos de dominio (`Book`, `Owner`, `Pet`, `Event`, `EventChanges`, `Registration`) en lugar de los DTO del enunciado. Los paquetes `controller` y `dto` están vacíos: crea los DTO de entrada y salida (con sus anotaciones de validación) y conviértelos a/desde el modelo en la capa del controlador.

Arranque: `mvn spring-boot:run` (puerto 8080).

# Ejercicio 1. Catálogo de libros

Vas a implementar un CRUD completo sobre un recurso simple con búsqueda por parámetros. En este ejercicio todos los códigos de respuesta se construyen con `ResponseEntity`.

## Código proporcionado

```java
public record Book(Long id, String isbn, String title, String author, int publicationYear, int pages) {
}
```

```java
public class DuplicateIsbnException extends RuntimeException {

    public DuplicateIsbnException(String isbn) {
        super("A book with ISBN " + isbn + " already exists");
    }
}
```

```java
@Service
public class BookService {

    private final Map<Long, Book> books = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public BookService() {
        create(new BookRequest("9788420412146", "Don Quijote de la Mancha", "Miguel de Cervantes", 1605, 1376));
        create(new BookRequest("9788437604596", "La Regenta", "Leopoldo Alas Clarín", 1884, 1040));
        create(new BookRequest("9788420665245", "Novelas ejemplares", "Miguel de Cervantes", 1613, 640));
    }

    /**
     * Devuelve los libros cuyo autor y título contienen los textos indicados,
     * sin distinguir mayúsculas. Un filtro null no se aplica.
     */
    public List<Book> search(String author, String title) {
        return books.values().stream()
                .filter(book -> author == null || containsIgnoreCase(book.author(), author))
                .filter(book -> title == null || containsIgnoreCase(book.title(), title))
                .sorted(Comparator.comparing(Book::id))
                .toList();
    }

    public Optional<Book> findById(long id) {
        return Optional.ofNullable(books.get(id));
    }

    /**
     * @throws DuplicateIsbnException si ya existe un libro con ese ISBN
     */
    public synchronized Book create(BookRequest request) {
        if (isbnInUse(request.isbn(), null)) {
            throw new DuplicateIsbnException(request.isbn());
        }
        long id = nextId.getAndIncrement();
        Book book = toBook(id, request);
        books.put(id, book);
        return book;
    }

    /**
     * Devuelve Optional.empty() si el libro no existe.
     *
     * @throws DuplicateIsbnException si el ISBN pertenece a otro libro
     */
    public synchronized Optional<Book> update(long id, BookRequest request) {
        if (!books.containsKey(id)) {
            return Optional.empty();
        }
        if (isbnInUse(request.isbn(), id)) {
            throw new DuplicateIsbnException(request.isbn());
        }
        Book book = toBook(id, request);
        books.put(id, book);
        return Optional.of(book);
    }

    /**
     * Devuelve true si el libro existía y se ha eliminado.
     */
    public synchronized boolean delete(long id) {
        return books.remove(id) != null;
    }

    private boolean isbnInUse(String isbn, Long excludedId) {
        return books.values().stream()
                .anyMatch(book -> book.isbn().equals(isbn) && !book.id().equals(excludedId));
    }

    private static Book toBook(long id, BookRequest request) {
        return new Book(id, request.isbn(), request.title(), request.author(),
                request.publicationYear(), request.pages());
    }

    private static boolean containsIgnoreCase(String text, String fragment) {
        return text.toLowerCase().contains(fragment.toLowerCase());
    }
}
```

## Endpoints

| Método | URL                               | Éxito | Errores       |
| ------ | --------------------------------- | ----- | ------------- |
| GET    | `/api/books?author=...&title=...` | 200   |               |
| GET    | `/api/books/{id}`                 | 200   | 404           |
| POST   | `/api/books`                      | 201   | 400, 409      |
| PUT    | `/api/books/{id}`                 | 200   | 400, 404, 409 |
| DELETE | `/api/books/{id}`                 | 204   | 404           |

Los dos parámetros de búsqueda son opcionales. Ejemplo de cuerpo para `POST` y `PUT`:

```json
{
  "isbn": "9788491050292",
  "title": "Luces de bohemia",
  "author": "Ramón María del Valle-Inclán",
  "publicationYear": 1924,
  "pages": 192
}
```

## Reglas de validación de `BookRequest`

| Campo             | Regla                                                        |
| ----------------- | ------------------------------------------------------------ |
| `isbn`            | Obligatorio, exactamente 13 dígitos                          |
| `title`           | Obligatorio, no puede estar en blanco, máximo 200 caracteres |
| `author`          | Obligatorio, no puede estar en blanco, máximo 100 caracteres |
| `publicationYear` | Obligatorio, entre 1450 y 2100                               |
| `pages`           | Obligatorio, mayor que cero                                  |

## Requisitos

Todos los métodos del controlador devuelven `ResponseEntity`. El 404 se obtiene a partir del `Optional` o del `boolean` que devuelve el servicio, y el 409 capturando `DuplicateIsbnException` con `try`/`catch` dentro del propio método. En este ejercicio no se permite usar `@ExceptionHandler` ni `ResponseStatusException`.

La respuesta del `POST` incluye la cabecera `Location` con la URL del libro creado (por ejemplo, `/api/books/4`).

## Comprueba tu implementación

Antes de lanzar cada petición, anota el código que esperas. Las peticiones se ejecutan en orden sobre los datos iniciales.

| #  | Petición                                                 | Código que predices | Código obtenido |
| -- | -------------------------------------------------------- | ------------------- | --------------- |
| 1  | `GET /api/books?author=cervantes`                        |                     |                 |
| 2  | `GET /api/books?author=borges`                           |                     |                 |
| 3  | `GET /api/books/99`                                      |                     |                 |
| 4  | `POST /api/books` con `isbn` = `"123"`                   |                     |                 |
| 5  | `POST /api/books` con el ISBN del libro 1                |                     |                 |
| 6  | `PUT /api/books/2` cambiando solo el título (mismo ISBN) |                     |                 |
| 7  | `PUT /api/books/2` con el ISBN del libro 1               |                     |                 |
| 8  | `PUT /api/books/99` con un cuerpo válido                 |                     |                 |
| 9  | `PUT /api/books/99` con `pages` = `0`                    |                     |                 |
| 10 | `DELETE /api/books/3`                                    |                     |                 |
| 11 | `DELETE /api/books/3` otra vez                           |                     |                 |

## Preguntas

1. La petición 2 no encuentra ningún libro. ¿Por qué no debe devolver 404? ¿Qué diferencia hay con la petición 3?
2. En la petición 9 el libro no existe y además el cuerpo es inválido. ¿Qué código has obtenido y qué te dice eso sobre el momento en que se ejecuta la validación?
3. Quita temporalmente `@Valid` y envía un `POST` sin el campo `pages`. ¿Qué código obtienes? Localiza en el servicio la línea que provoca el error y explica por qué.
4. La regla de `publicationYear` sería más correcta como «no posterior al año actual». ¿Puedes expresarla con las anotaciones estándar de `jakarta.validation`?
5. `DELETE` es idempotente según HTTP, pero las peticiones 10 y 11 devuelven códigos distintos. ¿Es una contradicción?

