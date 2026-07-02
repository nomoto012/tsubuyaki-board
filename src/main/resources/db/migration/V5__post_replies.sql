CREATE SEQUENCE post_replies_seq START WITH 1 INCREMENT BY 1 NOCACHE;

CREATE TABLE post_replies (
    id          NUMBER(19)         NOT NULL,
    post_id     NUMBER(19)         NOT NULL,
    body        VARCHAR2(280 CHAR) NOT NULL,
    created_at  TIMESTAMP(6)       NOT NULL,
    CONSTRAINT post_replies_pk PRIMARY KEY (id),
    CONSTRAINT post_replies_post_fk FOREIGN KEY (post_id) REFERENCES posts(id)
);

CREATE INDEX post_replies_post_id_created_at_idx ON post_replies (post_id, created_at);
