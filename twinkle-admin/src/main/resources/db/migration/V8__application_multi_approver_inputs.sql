-- Additive business input facts only. Per-person votes/rounds remain in engine task history.
ALTER TABLE biz_application
  ADD COLUMN review_mode VARCHAR(10) NOT NULL DEFAULT 'single' COMMENT 'single/all/any review mode',
  ADD COLUMN approval_mode VARCHAR(10) NOT NULL DEFAULT 'single' COMMENT 'single/all/any final approval mode',
  ADD COLUMN reviewer_list TEXT NULL COMMENT 'Validated ordered account list JSON; legacy null falls back to reviewer',
  ADD COLUMN approver_list TEXT NULL COMMENT 'Validated ordered account list JSON; legacy null falls back to approver';
