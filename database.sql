-- Base de datos del ejercicio 1 (catálogo de libros).
-- Ejecutar como root:  mysql -u root -p < database.sql
-- Vuelve a crear la base de datos desde cero, así que también sirve para restaurar los datos iniciales.

DROP DATABASE IF EXISTS library;
CREATE DATABASE library CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

CREATE USER IF NOT EXISTS 'library'@'%' IDENTIFIED BY 'library';
GRANT ALL PRIVILEGES ON library.* TO 'library'@'%';

USE library;

CREATE TABLE book (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    isbn             CHAR(13)     NOT NULL,
    title            VARCHAR(200) NOT NULL,
    author           VARCHAR(100) NOT NULL,
    publication_year INT          NOT NULL,
    pages            INT          NOT NULL,
    CONSTRAINT pk_book PRIMARY KEY (id),
    CONSTRAINT uk_book_isbn UNIQUE (isbn)
);

INSERT INTO book (isbn, title, author, publication_year, pages) VALUES
    ('9788420412146', 'Don Quijote de la Mancha', 'Miguel de Cervantes',  1605, 1376),
    ('9788437604596', 'La Regenta',               'Leopoldo Alas Clarín', 1884, 1040),
    ('9788420665245', 'Novelas ejemplares',       'Miguel de Cervantes',  1613,  640);
