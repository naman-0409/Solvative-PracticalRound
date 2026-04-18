drop table if exists app_users;
drop table if exists loans;
drop table if exists members;
drop table if exists books;

create table books (
    id uuid primary key,
    isbn varchar(14) not null unique,
    title varchar(255) not null,
    author varchar(255) not null,
    genre varchar(100),
    total_copies integer not null check (total_copies >= 1),
    available_copies integer not null check (available_copies >= 0 and available_copies <= total_copies)
);

create table members (
    id uuid primary key,
    email varchar(255) not null unique,
    name varchar(255) not null,
    membership_status varchar(20) not null,
    joined_at timestamp not null
);

create table loans (
    id uuid primary key,
    book_id uuid not null,
    member_id uuid not null,
    borrowed_at timestamp not null,
    due_date timestamp not null,
    returned_at timestamp,
    status varchar(20) not null,
    constraint fk_loans_book foreign key (book_id) references books(id),
    constraint fk_loans_member foreign key (member_id) references members(id)
);

create table app_users (
    id uuid primary key,
    username varchar(255) not null unique,
    password varchar(255) not null,
    role varchar(20) not null,
    member_id uuid,
    constraint fk_app_users_member foreign key (member_id) references members(id)
);
