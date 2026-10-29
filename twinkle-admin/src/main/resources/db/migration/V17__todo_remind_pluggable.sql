-- P-todo-remind: pluggable todo remind orchestration (default OFF). Additive only; V1–V16 / B* unchanged.
-- No public REST. Notifier is SPI; no DingTalk dependency. Does not alter WorkItemFact /workbench contracts.

CREATE TABLE todo_remind_rule (
  id BIGINT NOT NULL AUTO_INCREMENT,
  rule_code VARCHAR(64) NOT NULL COMMENT 'stable rule key',
  biz_model VARCHAR(64) NOT NULL COMMENT 'registered workflow biz model',
  channel VARCHAR(32) NOT NULL DEFAULT 'log' COMMENT 'notifier channel key',
  enabled TINYINT(1) NOT NULL DEFAULT 1 COMMENT 'rule-level enable; global switch still gates',
  interval_minutes INT NOT NULL DEFAULT 60 COMMENT 'min minutes between sends for same item',
  batch_limit INT NOT NULL DEFAULT 100 COMMENT 'max items per send batch',
  create_id BIGINT NULL,
  create_by VARCHAR(64) NULL,
  create_name VARCHAR(100) NULL,
  create_time DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  update_id BIGINT NULL,
  update_by VARCHAR(64) NULL,
  update_name VARCHAR(100) NULL,
  update_time DATETIME(3) NULL,
  remark VARCHAR(1000) NULL,
  is_del INT NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uk_todo_remind_rule_code (rule_code),
  KEY idx_todo_remind_rule_model (biz_model, is_del)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE todo_remind_item (
  id BIGINT NOT NULL AUTO_INCREMENT,
  rule_id BIGINT NOT NULL,
  biz_model VARCHAR(64) NOT NULL,
  biz_id BIGINT NOT NULL,
  task_kind VARCHAR(32) NOT NULL COMMENT 'approve/resubmit',
  assignee VARCHAR(64) NOT NULL COMMENT 'activiti task assignee username',
  title VARCHAR(200) NULL,
  status VARCHAR(32) NOT NULL DEFAULT 'pending' COMMENT 'pending/sent/closed/failed',
  next_send_time DATETIME(3) NULL,
  last_send_time DATETIME(3) NULL,
  send_count INT NOT NULL DEFAULT 0,
  last_error VARCHAR(1000) NULL,
  create_id BIGINT NULL,
  create_by VARCHAR(64) NULL,
  create_name VARCHAR(100) NULL,
  create_time DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  update_id BIGINT NULL,
  update_by VARCHAR(64) NULL,
  update_name VARCHAR(100) NULL,
  update_time DATETIME(3) NULL,
  remark VARCHAR(1000) NULL,
  is_del INT NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uk_todo_remind_item (biz_model, biz_id, task_kind, assignee),
  KEY idx_todo_remind_pending (status, next_send_time, id),
  KEY idx_todo_remind_biz (biz_model, biz_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE todo_remind_send_log (
  id BIGINT NOT NULL AUTO_INCREMENT,
  item_id BIGINT NOT NULL,
  channel VARCHAR(32) NOT NULL,
  success TINYINT(1) NOT NULL,
  message VARCHAR(1000) NULL,
  sent_at DATETIME(3) NOT NULL,
  create_id BIGINT NULL,
  create_by VARCHAR(64) NULL,
  create_name VARCHAR(100) NULL,
  create_time DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  update_id BIGINT NULL,
  update_by VARCHAR(64) NULL,
  update_name VARCHAR(100) NULL,
  update_time DATETIME(3) NULL,
  remark VARCHAR(1000) NULL,
  is_del INT NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  KEY idx_todo_remind_send_item (item_id, sent_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO sys_config (config_name, config_key, config_value, config_type, create_by, create_time, remark)
VALUES
('待办提醒总开关', 'todo.remind.enabled', 'false', 'Y', 'bootstrap', NOW(), 'P-todo-remind: default OFF; no sync/schedule/send when false'),
('待办提醒通道', 'todo.remind.channel', 'log', 'Y', 'bootstrap', NOW(), 'P-todo-remind: notifier SPI channel (noop|log|inapp); no DingTalk'),
('待办提醒批次上限', 'todo.remind.batch-limit', '100', 'Y', 'bootstrap', NOW(), 'P-todo-remind: max pending items per send batch');

INSERT INTO todo_remind_rule
(rule_code, biz_model, channel, enabled, interval_minutes, batch_limit, create_by, create_time, remark)
VALUES
('application_pending', 'biz_application', 'log', 1, 60, 100, 'bootstrap', NOW(), '通用审批样例待办提醒'),
('supplier_pending', 'biz_supplier', 'log', 1, 60, 100, 'bootstrap', NOW(), '业务功能示例待办提醒');

-- Job paused by default (status=1). Even if resumed, AppService still short-circuits when todo.remind.enabled=false.
INSERT INTO sys_job
(job_name, job_group, invoke_target, cron_expression, misfire_policy, concurrent, status, create_by, create_time, remark)
VALUES
('待办提醒发送', 'DEFAULT', 'todoRemindTask.sendPending()', '0 0/15 * * * ?', '3', '1', '1', 'bootstrap', NOW(), 'P-todo-remind: paused; gated by todo.remind.enabled');
