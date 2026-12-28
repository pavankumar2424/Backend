CREATE TABLE kyc_applications (
    id VARCHAR(36) PRIMARY KEY,
    customer_id VARCHAR(64) NOT NULL,
    active_customer_id VARCHAR(64) UNIQUE,
    status VARCHAR(16) NOT NULL,
    document_category VARCHAR(40) NOT NULL,
    training_filename VARCHAR(120) NOT NULL,
    attested BOOLEAN NOT NULL,
    reviewer_id VARCHAR(64),
    decision_reason VARCHAR(500),
    created_at TIMESTAMP(6) NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT ck_kyc_status CHECK (status IN ('DRAFT', 'SUBMITTED', 'APPROVED', 'REJECTED'))
);
CREATE INDEX ix_kyc_customer_created ON kyc_applications(customer_id, created_at);
CREATE INDEX ix_kyc_queue ON kyc_applications(status, reviewer_id);

CREATE TABLE kyc_verification_history (
    id VARCHAR(36) PRIMARY KEY,
    application_id VARCHAR(36) NOT NULL,
    reviewer_id VARCHAR(64) NOT NULL,
    action VARCHAR(16) NOT NULL,
    reason VARCHAR(500),
    created_at TIMESTAMP(6) NOT NULL,
    CONSTRAINT fk_kyc_history_application FOREIGN KEY (application_id) REFERENCES kyc_applications(id)
);
CREATE INDEX ix_kyc_history_application ON kyc_verification_history(application_id, created_at);

CREATE TABLE audit_events (
    id VARCHAR(255) PRIMARY KEY,
    actor_id VARCHAR(255) NOT NULL,
    action VARCHAR(255) NOT NULL,
    resource_id VARCHAR(255) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL
);
CREATE INDEX ix_kyc_audit_time ON audit_events(created_at);