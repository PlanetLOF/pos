-- Capture lifecycle for payments (cash is captured locally, cards via a gateway)
alter table payments add column status varchar(32) not null default 'CAPTURED';
alter table payments add column provider_reference varchar(128);
alter table payments add column gateway_key varchar(128);
create index idx_payments_status on payments(status);
