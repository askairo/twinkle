-- Summary capacity for up to 30 canonical usernames/IDs/names; per-person history remains engine-owned.
-- V8 is already applied in verification and is not edited.
ALTER TABLE biz_workflow
  MODIFY COLUMN approver_by VARCHAR(2048) NULL,
  MODIFY COLUMN approver_name VARCHAR(2048) NULL,
  MODIFY COLUMN approver_id VARCHAR(2048) NULL;
