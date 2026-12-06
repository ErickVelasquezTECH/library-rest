# Catálogo de libros

API REST con Spring Boot para listar, consultar, crear, actualizar y eliminar libros.

| Método | Ruta | Acción |
| --- | --- | --- |
| GET | `/books` | Listar y filtrar por `author` o `title` |
| GET | `/books/{id}` | Consultar un libro |
| POST | `/books` | Crear un libro |
| PUT | `/books/{id}` | Actualizar un libro |
| DELETE | `/books/{id}` | Eliminar un libro |

## Base de datos y arranque

MySQL guarda los libros. Docker Compose ejecuta `database.sql` al inicializar la base de datos para crear la tabla y cargar los libros iniciales.

Ejecuta `docker compose up` para arrancar MySQL y la API en `http://localhost:8080/books`.

## Gestión de errores

- `400` si los datos de la petición son inválidos.
- `404` si el libro no existe.
- `409` si el ISBN está duplicado.
