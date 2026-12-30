CREATE TABLE samples (
    id BIGINT NOT NULL AUTO_INCREMENT,
    status VARCHAR(20) NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
);
