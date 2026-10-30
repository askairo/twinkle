-- Remove unused RuoYi monitor menu seeds (cache/server/online/druid) from managed databases (P-scaffold-dead-monitor-ruoyi).
-- New empty installs use B24 which omits menu ids 109/111/112/113/114 and F buttons 1046–1048.
-- Keeps parent「系统监控」menu id=2 and Job menu 110 (+ F 1049+). No DROP TABLE (no independent business tables).
-- Does NOT rewrite frozen V1–V23 / B13–B23.
DELETE FROM sys_role_menu WHERE menu_id IN (109, 111, 112, 113, 114, 1046, 1047, 1048);
DELETE FROM sys_menu WHERE menu_id IN (109, 111, 112, 113, 114, 1046, 1047, 1048);
