# Catálogo de libros

API REST con Spring Boot para listar, consultar, crear, actualizar y eliminar libros.

| Método | Ruta | Acción |
| --- | --- | --- |
| GET | `/books` | Listar y filtrar por autor y título (`author` y `title` son opcionales) |
| GET | `/books/{id}` | Consultar un libro |
| POST | `/books` | Crear un libro |
| PUT | `/books/{id}` | Actualizar un libro |
| DELETE | `/books/{id}` | Eliminar un libro |

## Base de datos y arranque

MySQL guarda los libros. En el primer arranque, Docker Compose ejecuta `database.sql` para crear la tabla y cargar los libros iniciales.

`docker compose up` para arrancar MySQL y la API en `http://localhost:8080/books`.

## Gestión de errores

`GlobalExceptionHandler` centraliza las respuestas de error en JSON con `@RestControllerAdvice`.

- `400` si falla la validación del cuerpo de la petición. Incluye los errores por campo.
- `409` si el ISBN está duplicado.
- `500` para las demás excepciones que llegan al manejador. Registra el error y devuelve un mensaje genérico.

El controlador devuelve `404` si el libro no existe.
