--liquibase formatted sql

--changeset hookline:002-sample-tenants
INSERT INTO tenants (id, name) VALUES
    ('11111111-1111-1111-1111-111111111111', 'Acme Billing'),
    ('22222222-2222-2222-2222-222222222222', 'Globex Shop');
