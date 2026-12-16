drop table if exists balance_histories cascade;
drop table if exists transactions cascade;
drop table if exists accounts cascade;
drop table if exists customers cascade;

create table customers (
    id bigserial primary key,
    customer_code varchar(20) not null unique,
    full_name varchar(100) not null,
    date_of_birth date,
    national_id varchar(12) not null unique,
    phone varchar(15) not null,
    email varchar(100),
    address varchar(255),
    status varchar(20) not null default 'ACTIVE' check (status in ('ACTIVE', 'INACTIVE')),
    created_at timestamp not null default now(),
    updated_at timestamp not null default now()
);

create index idx_customers_phone on customers(phone);
create index idx_customers_full_name on customers(full_name);
create index idx_customers_status on customers(status);

create table accounts (
    id bigserial primary key,
    account_number varchar(30) not null unique,
    customer_id bigint not null references customers(id),
    account_type varchar(20) not null check (account_type in ('PAYMENT', 'SAVING')),
    balance numeric(19,2) not null default 0 check (balance >= 0),
    status varchar(20) not null default 'ACTIVE' check (status in ('ACTIVE', 'LOCKED', 'CLOSED')),
    created_at timestamp not null default now(),
    updated_at timestamp not null default now()
);

create index idx_accounts_customer_id on accounts(customer_id);
create index idx_accounts_status on accounts(status);

create table transactions (
    id bigserial primary key,
    transaction_code varchar(30) not null unique,
    source_account_id bigint references accounts(id),
    destination_account_id bigint references accounts(id),
    transaction_type varchar(20) not null check (transaction_type in ('DEPOSIT', 'WITHDRAW', 'TRANSFER')),
    amount numeric(19,2) not null check (amount > 0),
    description varchar(255),
    status varchar(20) not null default 'PENDING' check (status in ('PENDING', 'SUCCESS', 'FAILED')),
    created_at timestamp not null default now(),
    constraint chk_transactions_accounts check (
        (transaction_type = 'DEPOSIT' and source_account_id is null and destination_account_id is not null)
        or (transaction_type = 'WITHDRAW' and source_account_id is not null and destination_account_id is null)
        or (transaction_type = 'TRANSFER' and source_account_id is not null and destination_account_id is not null and source_account_id <> destination_account_id)
    )
);

create index idx_transactions_source_date on transactions(source_account_id, created_at desc);
create index idx_transactions_destination_date on transactions(destination_account_id, created_at desc);
create index idx_transactions_type_date on transactions(transaction_type, created_at desc);

create table balance_histories (
    id bigserial primary key,
    transaction_id bigint not null references transactions(id),
    account_id bigint not null references accounts(id),
    amount numeric(19,2) not null check (amount <> 0),
    balance_before numeric(19,2) not null check (balance_before >= 0),
    balance_after numeric(19,2) not null check (balance_after >= 0),
    created_at timestamp not null default now(),
    constraint chk_balance_histories_amount check (balance_after = balance_before + amount)
);

create index idx_balance_histories_account_date on balance_histories(account_id, created_at desc);
create index idx_balance_histories_transaction on balance_histories(transaction_id);
