-- Store
create table stores (
    id uuid primary key,
    code varchar(64) not null unique,
    name varchar(255) not null,
    address varchar(512),
    timezone varchar(64),
    active boolean not null default true,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    version bigint not null default 0
);

create table registers (
    id uuid primary key,
    store_id uuid not null references stores(id),
    code varchar(64) not null,
    name varchar(255) not null,
    active boolean not null default true,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    version bigint not null default 0,
    unique (store_id, code)
);
create index idx_registers_store on registers(store_id);

create table employees (
    id uuid primary key,
    store_id uuid not null references stores(id),
    first_name varchar(255) not null,
    last_name varchar(255) not null,
    email varchar(255) not null unique,
    role varchar(32) not null,
    active boolean not null default true,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    version bigint not null default 0
);
create index idx_employees_store on employees(store_id);

-- Catalog
create table products (
    id uuid primary key,
    sku varchar(64) not null unique,
    name varchar(255) not null,
    description text,
    active boolean not null default true,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    version bigint not null default 0
);

create table variants (
    id uuid primary key,
    product_id uuid not null references products(id),
    name varchar(255) not null,
    price numeric(19,4) not null,
    currency varchar(3) not null,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    version bigint not null default 0
);
create index idx_variants_product on variants(product_id);

create table barcodes (
    id uuid primary key,
    variant_id uuid not null references variants(id),
    value varchar(64) not null unique,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    version bigint not null default 0
);

create table rfid_tags (
    id uuid primary key,
    variant_id uuid not null references variants(id),
    epc varchar(128) not null unique,
    status varchar(32) not null,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    version bigint not null default 0
);

-- Inventory
create table stock_levels (
    id uuid primary key,
    store_id uuid not null references stores(id),
    variant_id uuid not null references variants(id),
    on_hand bigint not null default 0,
    reserved bigint not null default 0,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    version bigint not null default 0,
    constraint uk_stock_store_variant unique (store_id, variant_id)
);
create index idx_stock_levels_store on stock_levels(store_id);

create table stock_movements (
    id uuid primary key,
    store_id uuid not null references stores(id),
    variant_id uuid not null references variants(id),
    quantity bigint not null,
    reason varchar(32) not null,
    reference_id uuid,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    version bigint not null default 0
);
create index idx_stock_movements_store on stock_movements(store_id);

create table purchase_orders (
    id uuid primary key,
    store_id uuid not null references stores(id),
    supplier_name varchar(255) not null,
    status varchar(32) not null,
    expected_date date,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    version bigint not null default 0
);
create index idx_po_store on purchase_orders(store_id);

create table purchase_order_lines (
    id uuid primary key,
    purchase_order_id uuid not null references purchase_orders(id),
    variant_id uuid not null references variants(id),
    quantity bigint not null,
    unit_cost numeric(19,4) not null,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    version bigint not null default 0
);

create table stock_transfers (
    id uuid primary key,
    from_store_id uuid not null references stores(id),
    to_store_id uuid not null references stores(id),
    status varchar(32) not null,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    version bigint not null default 0
);

create table stocktakes (
    id uuid primary key,
    store_id uuid not null references stores(id),
    status varchar(32) not null,
    notes text,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    version bigint not null default 0
);

-- Sales
create table sales (
    id uuid primary key,
    store_id uuid not null references stores(id),
    register_id uuid references registers(id),
    employee_id uuid references employees(id),
    customer_id uuid,
    status varchar(32) not null,
    total_amount numeric(19,4) not null,
    currency varchar(3) not null,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    version bigint not null default 0
);
create index idx_sales_store on sales(store_id);

create table sale_lines (
    id uuid primary key,
    sale_id uuid not null references sales(id),
    variant_id uuid not null references variants(id),
    quantity bigint not null,
    unit_price numeric(19,4) not null,
    line_total numeric(19,4) not null,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    version bigint not null default 0
);
create index idx_sale_lines_sale on sale_lines(sale_id);

create table payments (
    id uuid primary key,
    sale_id uuid not null references sales(id),
    method varchar(32) not null,
    amount numeric(19,4) not null,
    currency varchar(3) not null,
    reference varchar(128),
    created_at timestamptz not null,
    updated_at timestamptz not null,
    version bigint not null default 0
);

create table sale_returns (
    id uuid primary key,
    sale_id uuid not null references sales(id),
    amount numeric(19,4) not null,
    reason text not null,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    version bigint not null default 0
);

-- Promotions
create table promotions (
    id uuid primary key,
    store_id uuid not null references stores(id),
    name varchar(255) not null,
    type varchar(32) not null,
    value numeric(19,4) not null,
    starts_at timestamptz,
    ends_at timestamptz,
    active boolean not null default true,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    version bigint not null default 0
);
create index idx_promotions_store on promotions(store_id);

create table coupons (
    id uuid primary key,
    code varchar(64) not null unique,
    promotion_id uuid not null references promotions(id),
    max_redemptions integer,
    redeemed_count integer not null default 0,
    active boolean not null default true,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    version bigint not null default 0
);

-- Loyalty
create table customers (
    id uuid primary key,
    first_name varchar(255) not null,
    last_name varchar(255) not null,
    email varchar(255) unique,
    phone varchar(64),
    created_at timestamptz not null,
    updated_at timestamptz not null,
    version bigint not null default 0
);

create table loyalty_accounts (
    id uuid primary key,
    customer_id uuid not null unique references customers(id),
    points bigint not null default 0,
    tier varchar(32) not null,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    version bigint not null default 0
);

create table points_transactions (
    id uuid primary key,
    loyalty_account_id uuid not null references loyalty_accounts(id),
    points bigint not null,
    type varchar(32) not null,
    reference_id uuid,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    version bigint not null default 0
);

-- B2B
create table business_accounts (
    id uuid primary key,
    company_name varchar(255) not null,
    tax_id varchar(64),
    credit_limit numeric(19,4),
    payment_terms_days integer not null default 30,
    active boolean not null default true,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    version bigint not null default 0
);

create table quotes (
    id uuid primary key,
    store_id uuid not null references stores(id),
    account_id uuid not null references business_accounts(id),
    status varchar(32) not null,
    total_amount numeric(19,4) not null,
    currency varchar(3) not null,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    version bigint not null default 0
);

create table invoices (
    id uuid primary key,
    store_id uuid not null references stores(id),
    account_id uuid not null references business_accounts(id),
    quote_id uuid references quotes(id),
    status varchar(32) not null,
    total_amount numeric(19,4) not null,
    currency varchar(3) not null,
    due_date date,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    version bigint not null default 0
);

-- Accounting
create table ledger_accounts (
    id uuid primary key,
    code varchar(32) not null unique,
    name varchar(255) not null,
    type varchar(16) not null,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    version bigint not null default 0
);

create table journal_entries (
    id uuid primary key,
    store_id uuid not null references stores(id),
    date date not null,
    description text not null,
    reference_type varchar(64),
    reference_id uuid,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    version bigint not null default 0
);
create index idx_journal_entries_store on journal_entries(store_id);

create table journal_lines (
    id uuid primary key,
    journal_entry_id uuid not null references journal_entries(id),
    ledger_account_id uuid not null references ledger_accounts(id),
    debit numeric(19,4) not null default 0,
    credit numeric(19,4) not null default 0,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    version bigint not null default 0
);

create table tax_rates (
    id uuid primary key,
    name varchar(64) not null unique,
    rate numeric(7,4) not null,
    active boolean not null default true,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    version bigint not null default 0
);

-- eCommerce
create table sales_channels (
    id uuid primary key,
    name varchar(255) not null unique,
    type varchar(32) not null,
    active boolean not null default true,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    version bigint not null default 0
);

create table channel_orders (
    id uuid primary key,
    channel_id uuid not null references sales_channels(id),
    store_id uuid references stores(id),
    external_order_id varchar(128) not null,
    status varchar(32) not null,
    total_amount numeric(19,4) not null,
    currency varchar(3) not null,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    version bigint not null default 0
);

create table sync_jobs (
    id uuid primary key,
    channel_id uuid not null references sales_channels(id),
    type varchar(32) not null,
    status varchar(32) not null,
    started_at timestamptz,
    finished_at timestamptz,
    message text,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    version bigint not null default 0
);

-- RFID
create table rfid_readers (
    id uuid primary key,
    store_id uuid not null references stores(id),
    name varchar(255) not null,
    serial_number varchar(128) not null unique,
    location varchar(255),
    active boolean not null default true,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    version bigint not null default 0
);

create table rfid_scan_sessions (
    id uuid primary key,
    store_id uuid not null references stores(id),
    reader_id uuid not null references rfid_readers(id),
    type varchar(32) not null,
    status varchar(32) not null,
    started_at timestamptz not null,
    ended_at timestamptz,
    tags_count integer not null default 0,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    version bigint not null default 0
);
