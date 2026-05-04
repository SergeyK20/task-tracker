CREATE SEQUENCE task_id_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE task(
                      id BIGINT DEFAULT nextval('task_id_seq') PRIMARY KEY,
                      name VARCHAR(1000) NOT NULL,
                      create_date TIMESTAMP NOT NULL,
                      execute_date TIMESTAMP NOT NULL
);