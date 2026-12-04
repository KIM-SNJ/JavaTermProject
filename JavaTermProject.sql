create table category(
    category_id varchar(5) not null primary key,
    category_name varchar(30) not null
);

create table supplier(
    supplier_id varchar(5) not null primary key,
    supplier_name varchar(50) not null,
    manager varchar(30),
    phone varchar(20)
);

create table product(
    product_id varchar(5) not null primary key,
    product_name varchar(50) not null,
    price int not null,
    stock int default 0 not null,
    min_stock int default 10 not null,
    category_id varchar(5) not null,
    supplier_id varchar(5) not null,
    foreign key(category_id) references category(category_id),
    foreign key(supplier_id) references supplier(supplier_id),
    check(stock >= 0)
);

create table stock_log(
    log_id int not null primary key,
    product_id varchar(5) not null,
    log_type varchar(10) not null,
    quantity int not null,
    log_date date not null,
    foreign key(product_id) references product(product_id)
);

create table sale(
    sale_id int not null primary key,
    sale_date date not null,
    pay_type varchar(10) not null,
    total_price int default 0 not null
);

create table sale_detail(
    sale_id int not null,
    product_id varchar(5) not null,
    quantity int not null,
    sale_price int not null,
    primary key(sale_id, product_id),
    foreign key(sale_id) references sale(sale_id),
    foreign key(product_id) references product(product_id)
);

insert into category values('c01', '음료');
insert into category values('c02', '과자');
insert into category values('c03', '라면');
insert into category values('c04', '유제품');
insert into category values('c05', '생활용품');

insert into supplier values('s01', '대한음료', '김도현', '02-555-0101');
insert into supplier values('s02', '우리제과', '이서연', '02-555-0102');
insert into supplier values('s03', '민국식품', '박준호', '031-555-0103');
insert into supplier values('s04', '새벽유업', '최하은', '031-555-0104');
insert into supplier values('s05', '깔끔생활', '정민재', '032-555-0105');

insert into product values('p01', '콜라 500ml', 2000, 38, 10, 'c01', 's01');
insert into product values('p02', '사이다 500ml', 1900, 43, 10, 'c01', 's01');
insert into product values('p03', '생수 2L', 1200, 5, 10, 'c01', 's01');
insert into product values('p04', '감자칩', 1700, 24, 10, 'c02', 's02');
insert into product values('p05', '초코과자', 1500, 23, 10, 'c02', 's02');
insert into product values('p06', '매운라면', 1100, 6, 10, 'c03', 's03');
insert into product values('p07', '짜장라면', 1300, 32, 10, 'c03', 's03');
insert into product values('p08', '흰우유 200ml', 1100, 4, 8, 'c04', 's04');
insert into product values('p09', '바나나맛우유', 1700, 20, 8, 'c04', 's04');
insert into product values('p10', '물티슈', 2500, 17, 5, 'c05', 's05');

insert into stock_log values(1, 'p01', '입고', 48, '26/11/25');
insert into stock_log values(2, 'p02', '입고', 48, '26/11/25');
insert into stock_log values(3, 'p03', '입고', 60, '26/11/25');
insert into stock_log values(4, 'p04', '입고', 30, '26/11/25');
insert into stock_log values(5, 'p05', '입고', 30, '26/11/25');
insert into stock_log values(6, 'p06', '입고', 40, '26/11/26');
insert into stock_log values(7, 'p07', '입고', 40, '26/11/26');
insert into stock_log values(8, 'p08', '입고', 24, '26/11/26');
insert into stock_log values(9, 'p09', '입고', 24, '26/11/26');
insert into stock_log values(10, 'p10', '입고', 20, '26/11/26');
insert into stock_log values(11, 'p08', '폐기', 2, '26/12/01');
insert into stock_log values(12, 'p05', '폐기', 1, '26/12/02');

insert into sale values(1, '26/11/28', '카드', 11400);
insert into sale values(2, '26/11/28', '현금', 18600);
insert into sale values(3, '26/11/29', '카드', 28000);
insert into sale values(4, '26/11/30', '카드', 30800);
insert into sale values(5, '26/12/01', '현금', 25300);
insert into sale values(6, '26/12/02', '카드', 63100);
insert into sale values(7, '26/12/03', '현금', 19400);

insert into sale_detail values(1, 'p01', 4, 2000);
insert into sale_detail values(1, 'p04', 2, 1700);
insert into sale_detail values(2, 'p03', 10, 1200);
insert into sale_detail values(2, 'p06', 6, 1100);
insert into sale_detail values(3, 'p06', 12, 1100);
insert into sale_detail values(3, 'p08', 8, 1100);
insert into sale_detail values(3, 'p01', 3, 2000);
insert into sale_detail values(4, 'p03', 20, 1200);
insert into sale_detail values(4, 'p09', 4, 1700);
insert into sale_detail values(5, 'p08', 10, 1100);
insert into sale_detail values(5, 'p04', 4, 1700);
insert into sale_detail values(5, 'p10', 3, 2500);
insert into sale_detail values(6, 'p03', 25, 1200);
insert into sale_detail values(6, 'p06', 16, 1100);
insert into sale_detail values(6, 'p01', 3, 2000);
insert into sale_detail values(6, 'p02', 5, 1900);
insert into sale_detail values(7, 'p05', 6, 1500);
insert into sale_detail values(7, 'p07', 8, 1300);

commit;

select * from category;
select * from supplier;
select * from product;
select * from stock_log;
select * from sale;
select * from sale_detail;