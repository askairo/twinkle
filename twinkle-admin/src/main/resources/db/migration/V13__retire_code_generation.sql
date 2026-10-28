-- Remove the retired runtime capability. V1-V12 remain immutable for checksum validation.
-- Existing generator configuration is intentionally retired; business/workflow tables are untouched.
DELETE rm FROM sys_role_menu rm
JOIN sys_menu m ON m.menu_id = rm.menu_id
WHERE m.perms LIKE 'tool:gen:%'
   OR m.component IN ('tool/gen/index', 'tool/gen/edit', 'tool/gen/preview')
   OR (m.path = 'gen' AND m.component LIKE 'tool/gen/%');

DELETE FROM sys_menu
WHERE perms LIKE 'tool:gen:%'
   OR component IN ('tool/gen/index', 'tool/gen/edit', 'tool/gen/preview')
   OR (path = 'gen' AND component LIKE 'tool/gen/%');

DELETE FROM sys_dict_data WHERE dict_type = 'sys_oper_type' AND dict_value = '8';
DROP TABLE IF EXISTS gen_table_column;
DROP TABLE IF EXISTS gen_table;
