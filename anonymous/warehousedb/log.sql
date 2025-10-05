create table log
(
    id          int auto_increment
        primary key,
    order_id    int            not null,
    client_id   int            not null,
    product_id  int            not null,
    quantity    int            not null,
    total_price decimal(10, 2) not null,
    constraint log_ibfk_1
        foreign key (order_id) references orders (id)
            on delete cascade
);

