create table if not exists books
(
    id             BIGSERIAL primary key,
    title          VARCHAR(255),
    publisher      VARCHAR(255),
    published_date VARCHAR(50),
    description    TEXT,
    isbn13         VARCHAR(20),
    image_link     VARCHAR(255)
);

create table if not exists book_authors
(
    book_id BIGINT not null references books (id) on delete cascade,
    author  VARCHAR(255)
);

create table if not exists users
(
    id       BIGSERIAL primary key,
    username VARCHAR(255) not null unique,
    password VARCHAR(255) not null
);

create type bookstatus as enum ("want to read", "reading", "read", "did not finish");

create table user_books
(
    user_id BIGINT not null references users (id),
    book_id BIGINT not null references books (id) on delete cascade,
    status  bookstatus,
    rating  SMALLINT check (rating >= 1 and rating <= 5),
    primary key (user_id, book_id)
);