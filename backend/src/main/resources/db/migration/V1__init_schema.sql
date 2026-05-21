create table books (
    id bigint not null auto_increment,
    title varchar(180) not null,
    author varchar(140) not null,
    isbn varchar(32) not null,
    category varchar(100),
    total_copies integer not null,
    available_copies integer not null,
    shelf_location varchar(80),
    deleted bit not null,
    created_at datetime(6) not null,
    updated_at datetime(6) not null,
    primary key (id),
    constraint uk_books_isbn unique (isbn),
    constraint chk_books_total_copies check (total_copies >= 0),
    constraint chk_books_available_copies check (available_copies >= 0),
    constraint chk_books_copy_balance check (available_copies <= total_copies)
);

create index idx_books_search on books (title, author, category);

create table members (
    id bigint not null auto_increment,
    name varchar(140) not null,
    email varchar(180) not null,
    status varchar(20) not null,
    created_at datetime(6) not null,
    updated_at datetime(6) not null,
    primary key (id),
    constraint uk_members_email unique (email)
);

create table loan_transactions (
    id bigint not null auto_increment,
    book_id bigint not null,
    member_id bigint not null,
    issued_at datetime(6) not null,
    due_date date not null,
    returned_at datetime(6),
    status varchar(20) not null,
    created_at datetime(6) not null,
    updated_at datetime(6) not null,
    primary key (id),
    constraint fk_loans_book foreign key (book_id) references books (id),
    constraint fk_loans_member foreign key (member_id) references members (id)
);

create index idx_loans_member on loan_transactions (member_id);
create index idx_loans_book on loan_transactions (book_id);
create index idx_loans_status on loan_transactions (status);
