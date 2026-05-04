CREATE SEQUENCE users_id_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE users(
                      id BIGINT DEFAULT nextval('users_id_seq') PRIMARY KEY,
                      name VARCHAR(255) NOT NULL,
                      password VARCHAR(255) NOT NULL
);