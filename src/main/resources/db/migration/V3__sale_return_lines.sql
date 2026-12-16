-- Persist what was actually returned so the same units cannot be restocked twice
create table sale_return_lines (
    id uuid primary key,
    sale_return_id uuid not null references sale_returns(id),
    variant_id uuid not null references variants(id),
    quantity bigint not null,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    version bigint not null default 0
);
create index idx_sale_return_lines_return on sale_return_lines(sale_return_id);
