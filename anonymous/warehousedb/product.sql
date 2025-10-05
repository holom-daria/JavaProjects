create table product
(
    id    int auto_increment
        primary key,
    name  varchar(100) not null,
    price int          null,
    stock int          not null
);

