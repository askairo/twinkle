-- Drop unused RuoYi notice stack from managed databases (P-scaffold-dead-sys-notice).
-- New empty installs use B22 which omits CREATE TABLE sys_notice and notice menu/dict seeds.
-- Does NOT rewrite frozen V1–V21 / B13 / B14 / B20 / B21.
DROP TABLE IF EXISTS sys_notice;
DELETE FROM sys_role_menu WHERE menu_id IN (107, 1035, 1036, 1037, 1038);
DELETE FROM sys_menu WHERE menu_id IN (107, 1035, 1036, 1037, 1038);
DELETE FROM sys_dict_data WHERE dict_type IN ('sys_notice_type', 'sys_notice_status');
DELETE FROM sys_dict_type WHERE dict_type IN ('sys_notice_type', 'sys_notice_status');
