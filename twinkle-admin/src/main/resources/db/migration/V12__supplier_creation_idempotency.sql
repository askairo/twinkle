-- Optional client intent key: retries resolve one committed creation, not a second supplier.
-- Retain keys on logically deleted records so replay cannot silently recreate a deleted draft.
ALTER TABLE biz_supplier
  ADD COLUMN create_request_key VARCHAR(36) NULL,
  ADD COLUMN create_request_hash VARCHAR(64) NULL,
  ADD UNIQUE KEY uk_supplier_creation_request (applicant_id,create_request_key);
