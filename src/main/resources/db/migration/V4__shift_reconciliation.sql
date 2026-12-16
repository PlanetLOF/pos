-- Link sales to the cashier shift that rang them
alter table sales add column shift_id uuid references shifts(id);
create index idx_sales_shift on sales(shift_id);

-- Cash drawer reconciliation recorded when a shift is closed
alter table shifts add column expected_cash numeric(19,4);
alter table shifts add column variance numeric(19,4);
