CREATE SCHEMA IF NOT EXISTS auth;

CREATE TABLE IF NOT EXISTS users (
    id uuid not null primary key,
    email varchar(255)
);