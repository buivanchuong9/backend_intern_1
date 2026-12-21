-- Du lieu mau, chay sau schema.sql (schema.sql xoa het bang roi tao lai)
-- So du cac tai khoan khop voi lich su giao dich ben duoi

insert into customers (customer_code, full_name, date_of_birth, national_id, phone, email, address, status) values
('CUS10000001', 'Nguyen Van An', '1995-03-12', '012345678901', '0901000001', 'an@example.com', 'Ha Noi', 'ACTIVE'),
('CUS10000002', 'Tran Thi Binh', '1998-07-25', '012345678902', '0901000002', 'binh@example.com', 'Da Nang', 'ACTIVE'),
('CUS10000003', 'Le Van Cuong', '1990-11-02', '012345678903', '0901000003', null, 'Hue', 'ACTIVE'),
('CUS10000004', 'Pham Thi Dung', '2000-01-30', '012345678904', '0901000004', 'dung@example.com', 'Can Tho', 'INACTIVE');

-- An co 2 tai khoan (thanh toan + tiet kiem), Binh 1 tai khoan, Cuong 1 tai khoan dang bi khoa
insert into accounts (account_number, customer_id, account_type, balance, status)
select '1000000001', id, 'PAYMENT', 5000000, 'ACTIVE' from customers where customer_code = 'CUS10000001';
insert into accounts (account_number, customer_id, account_type, balance, status)
select '1000000002', id, 'SAVING', 20000000, 'ACTIVE' from customers where customer_code = 'CUS10000001';
insert into accounts (account_number, customer_id, account_type, balance, status)
select '1000000003', id, 'PAYMENT', 4000000, 'ACTIVE' from customers where customer_code = 'CUS10000002';
insert into accounts (account_number, customer_id, account_type, balance, status)
select '1000000004', id, 'PAYMENT', 0, 'LOCKED' from customers where customer_code = 'CUS10000003';

-- giao dich
insert into transactions (transaction_code, source_account_id, destination_account_id, transaction_type, amount, description, status, created_at) values
('TXNSEED0001', null, (select id from accounts where account_number = '1000000001'), 'DEPOSIT', 10000000, 'Nap tien ban dau', 'SUCCESS', now() - interval '5 days'),
('TXNSEED0002', null, (select id from accounts where account_number = '1000000002'), 'DEPOSIT', 20000000, 'Gui tiet kiem', 'SUCCESS', now() - interval '4 days'),
('TXNSEED0003', null, (select id from accounts where account_number = '1000000003'), 'DEPOSIT', 1000000, 'Nap tien ban dau', 'SUCCESS', now() - interval '3 days'),
('TXNSEED0004', (select id from accounts where account_number = '1000000001'), null, 'WITHDRAW', 2000000, 'Rut tien mat', 'SUCCESS', now() - interval '2 days'),
('TXNSEED0005', (select id from accounts where account_number = '1000000001'), (select id from accounts where account_number = '1000000003'), 'TRANSFER', 3000000, 'Chuyen tien tra no', 'SUCCESS', now() - interval '1 day');

-- lich su bien dong so du, balance_after = balance_before + amount
insert into balance_histories (transaction_id, account_id, amount, balance_before, balance_after, created_at)
select t.id, a.id, v.amount, v.before, v.after, t.created_at
from (values
('TXNSEED0001', '1000000001', 10000000, 0, 10000000),
('TXNSEED0002', '1000000002', 20000000, 0, 20000000),
('TXNSEED0003', '1000000003', 1000000, 0, 1000000),
('TXNSEED0004', '1000000001', -2000000, 10000000, 8000000),
('TXNSEED0005', '1000000001', -3000000, 8000000, 5000000),
('TXNSEED0005', '1000000003', 3000000, 1000000, 4000000)
) as v(code, account_number, amount, before, after)
join transactions t on t.transaction_code = v.code
join accounts a on a.account_number = v.account_number;
