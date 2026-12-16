-- Cost snapshot so each sale line can post COGS against inventory
alter table variants add column unit_cost numeric(19,4) not null default 0;
alter table sale_lines add column unit_cost numeric(19,4) not null default 0;
