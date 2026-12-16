create table customers (
    id BIGSERIAL PRIMARY KEY,
    customer_code VARCHAR(20) NOT NULL UNIQUE,
    full_name varchar(100) not null,
    date_of_birth date,
    national_id varchar(12) not null unique,
    phone varchar(15) not null,
    email varchar(100),
    address varchar(255),
    status varchar(20) not null default 'active'check (status in ('active', 'inactive')),
    created_at timestamp not null default now(),
    update_at timestamp not null default now()
);

create index idx_customers_phone on customers(phone);
create index idx_customers_full_name on customers(full_name);

create table account (
    id bigserial primary key,
    accounts_number varchar(30) not null unique,
    customer_id BIGINT NOT NULL REFERENCES customers(id)
    account_type varchar(20) not null and check (account_type in ('payment', 'saving')),
    balance numeric(19,2) not null default 0 and check(balance >= 0),
    status varchar(20) not null default 'active' check (status in ('active', 'locked', 'closed')),
    created_at timestamp not null default now(),
    update_at timestamp not null default now()
);

create index idx_accounts_customer_id on account(customer_id);

create table transactions (
    id bigserial primary key,
    transaction_code varchar(30) not null unique ,
    source_account_id bigint references account(id),
    destination_account_id bigint references account(id),

)