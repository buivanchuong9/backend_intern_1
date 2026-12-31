begin;

create table if not exists transaction_limits (
    customer_type varchar(255) primary key check (customer_type in ('STANDARD', 'PREMIUM', 'VIP')),
    per_transaction numeric(19,2) not null check (per_transaction >=0),
    daily_amount numeric(19,2) not null check (daily_amount >=0),
    daily_count int not null check (daily_count >=0)
);
insert into transaction_limits (customer_type, per_transaction, daily_amount, daily_count) values
    ('STANDARD', 20000000, 50000000, 10), ('VIP', 100000000, 500000000, 50), ('PREMIUM', 500000000, 2000000000, 100)
on conflict (customer_type) do nothing;

commit;