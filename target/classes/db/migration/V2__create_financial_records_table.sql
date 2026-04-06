-- ============================================================
-- V2 : Create financial_records table
-- ============================================================

CREATE TABLE IF NOT EXISTS financial_records (
    id          BIGINT          NOT NULL AUTO_INCREMENT,
    amount      DECIMAL(15,2)   NOT NULL,
    type        ENUM('INCOME','EXPENSE') NOT NULL,
    category    VARCHAR(100)    NOT NULL,
    date        DATE            NOT NULL,
    notes       VARCHAR(500),
    deleted     TINYINT(1)      NOT NULL DEFAULT 0,
    created_by  BIGINT          NOT NULL,
    created_at  DATETIME        NOT NULL,
    updated_at  DATETIME,

    CONSTRAINT pk_financial_records PRIMARY KEY (id),
    CONSTRAINT fk_records_created_by
        FOREIGN KEY (created_by)
        REFERENCES users (id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
);

CREATE INDEX idx_records_type     ON financial_records (type);
CREATE INDEX idx_records_category ON financial_records (category);
CREATE INDEX idx_records_date     ON financial_records (date);
CREATE INDEX idx_records_deleted  ON financial_records (deleted);