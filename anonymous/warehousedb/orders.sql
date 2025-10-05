create table orders
(
    id         int auto_increment
        primary key,
    client_id  int null,
    product_id int null,
    quantity   int null,
    constraint orders_ibfk_1
        foreign key (client_id) references client (id)
            on delete cascade,
    constraint orders_ibfk_2
        foreign key (product_id) references product (id)
);

create index product_id
    on orders (product_id);

