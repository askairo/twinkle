-- Leave assignment explicit: administrators configure business role -> active account.
-- No hardcoded approver or password. Preserve any already-configured same role.
INSERT INTO sys_dict_data(dict_sort,dict_label,dict_value,dict_type,status,create_by,create_time)
SELECT 1001,'supplier_review_role','','workflow_role','0','bootstrap',NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type='workflow_role' AND dict_label='supplier_review_role');
INSERT INTO sys_dict_data(dict_sort,dict_label,dict_value,dict_type,status,create_by,create_time)
SELECT 1002,'supplier_approve_role','','workflow_role','0','bootstrap',NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type='workflow_role' AND dict_label='supplier_approve_role');
