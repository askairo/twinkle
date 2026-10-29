-- P-supplier-neutralize: rename biz-sample supplier tech ids → bizExample / biz_example.
-- Additive only. Does NOT rewrite V1–V17 / B* install history.
-- Engine Activiti historic process definition rows are left as-is; Bootstrap deploys
-- twinkleBizExampleOnboarding for new instances. In-flight twinkleSupplierOnboarding
-- instances remain on prior definition versions (documented residual).

-- 1) Drop FK so table/column renames can proceed.
ALTER TABLE biz_supplier_contact DROP FOREIGN KEY fk_supplier_contact;

-- 2) Rename tables (data preserved).
RENAME TABLE biz_supplier TO biz_example;
RENAME TABLE biz_supplier_contact TO biz_example_contact;

-- 3) Rename domain columns to match Java bizExample* fields.
ALTER TABLE biz_example
  CHANGE COLUMN supplier_code biz_example_code VARCHAR(32) NOT NULL,
  CHANGE COLUMN supplier_name biz_example_name VARCHAR(200) NOT NULL;

ALTER TABLE biz_example_contact
  CHANGE COLUMN supplier_id biz_example_id BIGINT NOT NULL;

-- 4) Recreate FK + refresh constraint/index names where cheap.
ALTER TABLE biz_example_contact
  ADD CONSTRAINT fk_biz_example_contact FOREIGN KEY (biz_example_id) REFERENCES biz_example(id);

-- Optional index renames (ignore if MySQL version/name already differs).
-- Keep unique/check names when RENAME TABLE retained them; add aliases only if missing.
-- uk_supplier_code / uk_supplier_live_credit / idx_* may still carry old names — acceptable residual.

-- 5) Menu path + permission codes (role_menu stays on menu_id).
UPDATE sys_menu
SET path = 'biz-examples',
    component = 'bizexample/index',
    perms = 'bizExample:list',
    update_by = 'bootstrap',
    update_time = NOW(),
    remark = 'P-supplier-neutralize: path/perms neutralized'
WHERE menu_id = 3100;

UPDATE sys_menu SET perms = 'bizExample:query',  update_by='bootstrap', update_time=NOW() WHERE menu_id = 3101 AND perms = 'supplier:query';
UPDATE sys_menu SET perms = 'bizExample:add',    update_by='bootstrap', update_time=NOW() WHERE menu_id = 3102 AND perms = 'supplier:add';
UPDATE sys_menu SET perms = 'bizExample:edit',   update_by='bootstrap', update_time=NOW() WHERE menu_id = 3103 AND perms = 'supplier:edit';
UPDATE sys_menu SET perms = 'bizExample:remove', update_by='bootstrap', update_time=NOW() WHERE menu_id = 3104 AND perms = 'supplier:remove';
UPDATE sys_menu SET perms = 'bizExample:submit', update_by='bootstrap', update_time=NOW() WHERE menu_id = 3105 AND perms = 'supplier:submit';
UPDATE sys_menu SET perms = 'bizExample:approve',update_by='bootstrap', update_time=NOW() WHERE menu_id = 3106 AND perms = 'supplier:approve';
UPDATE sys_menu SET perms = 'bizExample:download',update_by='bootstrap', update_time=NOW() WHERE menu_id = 3107 AND perms = 'supplier:download';
UPDATE sys_menu SET perms = 'bizExample:manage', update_by='bootstrap', update_time=NOW() WHERE menu_id = 3108 AND perms = 'supplier:manage';

-- Catch-all for any other supplier:* menu rows.
UPDATE sys_menu
SET perms = REPLACE(perms, 'supplier:', 'bizExample:'),
    update_by = 'bootstrap',
    update_time = NOW()
WHERE perms LIKE 'supplier:%';

-- 6) SysCode rule: supplier → bizExample (one-shot; no long dual-track).
UPDATE sys_code
SET code = 'bizExample',
    name = '业务功能示例编号',
    update_by = 'bootstrap',
    update_time = NOW()
WHERE code = 'supplier' AND is_del = 0;

-- 7) Dict type/values for sample status.
UPDATE sys_dict_type
SET dict_type = 'twinkle_biz_example_status',
    dict_name = '业务功能示例状态',
    update_by = 'bootstrap',
    update_time = NOW()
WHERE dict_type = 'twinkle_supplier_status';

UPDATE sys_dict_data
SET dict_type = 'twinkle_biz_example_status',
    update_by = 'bootstrap',
    update_time = NOW()
WHERE dict_type = 'twinkle_supplier_status';

-- 8) Workflow role labels used by BPMN assignee expressions.
UPDATE sys_dict_data
SET dict_label = 'bizExample_review_role',
    update_by = 'bootstrap',
    update_time = NOW()
WHERE dict_type = 'workflow_role' AND dict_label = 'supplier_review_role';

UPDATE sys_dict_data
SET dict_label = 'bizExample_approve_role',
    update_by = 'bootstrap',
    update_time = NOW()
WHERE dict_type = 'workflow_role' AND dict_label = 'supplier_approve_role';

-- 9) Twinkle-side biz_model keys (workflow / attachments / reports / todo-remind).
UPDATE biz_workflow
SET biz_model = 'biz_example',
    update_by = 'bootstrap',
    update_time = NOW()
WHERE biz_model = 'biz_supplier';

UPDATE biz_common_attachment
SET biz_model = 'biz_example',
    update_by = 'bootstrap',
    update_time = NOW()
WHERE biz_model = 'biz_supplier';

UPDATE biz_report_task
SET biz_model = 'biz_example',
    update_by = 'bootstrap',
    update_time = NOW()
WHERE biz_model = 'biz_supplier';

UPDATE todo_remind_rule
SET rule_code = 'bizExample_pending',
    biz_model = 'biz_example',
    update_by = 'bootstrap',
    update_time = NOW(),
    remark = '业务功能示例待办提醒'
WHERE rule_code = 'supplier_pending' OR biz_model = 'biz_supplier';

-- Approval records if present
UPDATE biz_workflow_approval_record
SET biz_model = 'biz_example'
WHERE biz_model = 'biz_supplier';

UPDATE todo_remind_item
SET biz_model = 'biz_example',
    update_by = 'bootstrap',
    update_time = NOW()
WHERE biz_model = 'biz_supplier';
