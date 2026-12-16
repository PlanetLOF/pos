-- Tax on catalog variants (tax rate applied to the tax-inclusive shelf price)
alter table variants add column tax_rate_id uuid references tax_rates(id);

-- Tax captured per sale line and per return
alter table sale_lines add column tax_amount numeric(19,4) not null default 0;
alter table sale_returns add column tax_amount numeric(19,4) not null default 0;

-- Refunds attributed to the drawer shift that paid them
alter table sale_returns add column shift_id uuid references shifts(id);
alter table sale_returns add column refund_method varchar(32);
create index idx_sale_returns_shift on sale_returns(shift_id);
