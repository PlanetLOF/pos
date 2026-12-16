-- Transactional outbox for domain events
create table domain_events (
    id uuid primary key,
    aggregate_type varchar(64) not null,
    aggregate_id uuid not null,
    event_type varchar(64) not null,
    payload text not null,
    status varchar(16) not null default 'PENDING',
    attempts integer not null default 0,
    last_error text,
    processed_at timestamptz,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    version bigint not null default 0
);
create index idx_domain_events_status_created on domain_events(status, created_at);

-- Idempotency keys for retried terminal requests
create table idempotency_records (
    id uuid primary key,
    idem_key varchar(128) not null,
    operation varchar(64) not null,
    resource_id uuid not null,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    version bigint not null default 0,
    constraint uk_idempotency_key_operation unique (idem_key, operation)
);

-- Audit trail
create table audit_logs (
    id uuid primary key,
    store_id uuid,
    actor varchar(255),
    action varchar(64) not null,
    entity_type varchar(64) not null,
    entity_id uuid,
    details text,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    version bigint not null default 0
);
create index idx_audit_logs_store on audit_logs(store_id);

-- Cashier shifts / cash drawer
create table shifts (
    id uuid primary key,
    store_id uuid not null references stores(id),
    register_id uuid not null references registers(id),
    employee_id uuid not null references employees(id),
    opening_float numeric(19,4) not null default 0,
    closing_count numeric(19,4),
    status varchar(16) not null,
    opened_at timestamptz not null,
    closed_at timestamptz,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    version bigint not null default 0
);
create index idx_shifts_store on shifts(store_id);

-- Seed chart of accounts used by sales posting
insert into ledger_accounts (id, code, name, type, created_at, updated_at, version) values
    ('00000000-0000-0000-0000-000000001000', '1000', 'Cash', 'ASSET', now(), now(), 0),
    ('00000000-0000-0000-0000-000000001100', '1100', 'Accounts Receivable', 'ASSET', now(), now(), 0),
    ('00000000-0000-0000-0000-000000001400', '1400', 'Inventory', 'ASSET', now(), now(), 0),
    ('00000000-0000-0000-0000-000000002200', '2200', 'Sales Tax Payable', 'LIABILITY', now(), now(), 0),
    ('00000000-0000-0000-0000-000000004000', '4000', 'Sales Revenue', 'REVENUE', now(), now(), 0),
    ('00000000-0000-0000-0000-000000004100', '4100', 'Sales Returns', 'REVENUE', now(), now(), 0),
    ('00000000-0000-0000-0000-000000005000', '5000', 'Cost of Goods Sold', 'EXPENSE', now(), now(), 0);
