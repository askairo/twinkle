-- P-workflow-role-dict: seed demo workflow_role assignees so bizExample submit works out of the box.
-- Additive only; V1–V19 / B* unchanged. Does not change approval-role abstract semantics
-- (labels remain role variables; values are system accounts, not sys_role keys).
-- Demo assignee = bootstrap admin username (default TWINKLE_ADMIN_USERNAME=admin).
-- Already-configured non-blank values are preserved.

-- 1) Ensure dict type exists (V1 normally creates it; keep idempotent for partial envs).
INSERT INTO sys_dict_type (dict_name, dict_type, status, create_by, create_time, remark)
SELECT '工作流角色', 'workflow_role', '0', 'bootstrap', NOW(), 'P-workflow-role-dict ensure type'
WHERE NOT EXISTS (SELECT 1 FROM sys_dict_type WHERE dict_type = 'workflow_role');

-- 2) Ensure post-neutralize labels exist (V11/V18 path; cover missing rows).
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, status, create_by, create_time, remark)
SELECT 1001, 'bizExample_review_role', 'admin', 'workflow_role', '0', 'bootstrap', NOW(), 'P-workflow-role-dict demo assignee'
WHERE NOT EXISTS (
  SELECT 1 FROM sys_dict_data WHERE dict_type = 'workflow_role' AND dict_label = 'bizExample_review_role'
);

INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, status, create_by, create_time, remark)
SELECT 1002, 'bizExample_approve_role', 'admin', 'workflow_role', '0', 'bootstrap', NOW(), 'P-workflow-role-dict demo assignee'
WHERE NOT EXISTS (
  SELECT 1 FROM sys_dict_data WHERE dict_type = 'workflow_role' AND dict_label = 'bizExample_approve_role'
);

-- 3) Fill blank values only — never overwrite operator-configured accounts.
UPDATE sys_dict_data
SET dict_value = 'admin',
    update_by = 'bootstrap',
    update_time = NOW(),
    remark = CASE
      WHEN remark IS NULL OR TRIM(remark) = '' THEN 'P-workflow-role-dict demo assignee'
      ELSE remark
    END
WHERE dict_type = 'workflow_role'
  AND dict_label IN ('bizExample_review_role', 'bizExample_approve_role')
  AND (dict_value IS NULL OR TRIM(dict_value) = '');
