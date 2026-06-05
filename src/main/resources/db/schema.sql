CREATE TABLE IF NOT EXISTS books (
    id             BIGSERIAL PRIMARY KEY,
    title          VARCHAR(255),
    publisher      VARCHAR(255),
    published_date VARCHAR(50),
    description    TEXT,
    isbn13         VARCHAR(20),
    image_link      VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS book_authors (
    book_id BIGINT NOT NULL REFERENCES books(id) ON DELETE CASCADE,
    author  VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS users (
    id       BIGSERIAL PRIMARY KEY,
    username VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
);
