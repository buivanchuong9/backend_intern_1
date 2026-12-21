# ERD

```mermaid
erDiagram
    CUSTOMERS ||--o{ ACCOUNTS : has
    ACCOUNTS ||--o{ TRANSACTIONS : source
    ACCOUNTS ||--o{ TRANSACTIONS : destination
    TRANSACTIONS ||--|{ BALANCE_HISTORIES : has
    ACCOUNTS ||--o{ BALANCE_HISTORIES : has

    CUSTOMERS {
        bigint id PK
        varchar customer_code
        varchar full_name
        date date_of_birth
        varchar national_id
        varchar phone
        varchar email
        varchar address
        varchar status
        timestamp created_at
        timestamp updated_at
    }
    ACCOUNTS {
        bigint id PK
        varchar account_number
        bigint customer_id FK
        varchar account_type
        numeric balance
        varchar status
        timestamp created_at
        timestamp updated_at
    }
    TRANSACTIONS {
        bigint id PK
        varchar transaction_code
        bigint source_account_id FK
        bigint destination_account_id FK
        varchar transaction_type
        numeric amount
        varchar description
        varchar status
        timestamp created_at
    }
    BALANCE_HISTORIES {
        bigint id PK
        bigint transaction_id FK
        bigint account_id FK
        numeric amount
        numeric balance_before
        numeric balance_after
        timestamp created_at
    }
```

Ghi chú:
- Một khách hàng có nhiều tài khoản.
- Nạp tiền thì chỉ có tài khoản đích, rút tiền thì chỉ có tài khoản nguồn, chuyển tiền thì có cả hai.
- Mỗi lần số dư thay đổi thì ghi 1 dòng vào balance_histories. Nạp/rút có 1 dòng, chuyển tiền có 2 dòng (nguồn trừ, đích cộng).
- amount trong balance_histories âm là trừ tiền, dương là cộng tiền. balance_after = balance_before + amount.
- customer_code, national_id, account_number, transaction_code là unique.
