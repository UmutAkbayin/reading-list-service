create table if not exists books
(
    id             BIGSERIAL primary key,
    title          VARCHAR(255),
    publisher      VARCHAR(255),
    published_date VARCHAR(50),
    description    TEXT,
    isbn13         VARCHAR(13),
    image_link     VARCHAR(255)
);;

create table if not exists book_authors
(
    book_id BIGINT not null references books (id) on delete cascade,
    author  VARCHAR(255)
);;

create table if not exists users
(
    id       BIGSERIAL primary key,
    username VARCHAR(255) not null unique,
    password VARCHAR(255) not null
);;

alter table users add column if not exists role VARCHAR(50) not null default 'USER';;

create table if not exists user_books
(
    id      BIGSERIAL primary key,
    user_id BIGINT not null references users (id),
    book_id BIGINT not null references books (id) on delete cascade,
    status  VARCHAR(50),
    rating  SMALLINT check (rating >= 1 and rating <= 5),
    unique (user_id, book_id)
);;
