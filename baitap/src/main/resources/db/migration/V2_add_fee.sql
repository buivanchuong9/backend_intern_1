begin;

alter table customers add column if not exists customer_type varchar(20) default 'STANDARD' check (customer_type in ('STANDARD', 'VIP', 'PREMIUM'));

alter table transactions add column if not exists fee numeric(19, 2) not null default 0 check (fee >= 0);

alter table balance_histories add column if not exists type varchar(20) not null default 'TRANSACTION' check (type in ('TRANSACTION', 'FEE'));

commit;