-- Individual EPC reads captured during a scan session
create table rfid_scan_reads (
    id uuid primary key,
    session_id uuid not null references rfid_scan_sessions(id),
    epc varchar(128) not null,
    variant_id uuid references variants(id),
    read_at timestamptz not null,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    version bigint not null default 0
);
create index idx_rfid_scan_reads_session on rfid_scan_reads(session_id);
