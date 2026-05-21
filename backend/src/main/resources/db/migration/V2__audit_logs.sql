create table audit_logs (
    id bigint not null auto_increment,
    action varchar(80) not null,
    entity_type varchar(80) not null,
    entity_id bigint not null,
    actor varchar(120) not null,
    details varchar(500) not null,
    created_at datetime(6) not null,
    primary key (id)
);

create index idx_audit_created_at on audit_logs (created_at);
create index idx_audit_entity on audit_logs (entity_type, entity_id);
