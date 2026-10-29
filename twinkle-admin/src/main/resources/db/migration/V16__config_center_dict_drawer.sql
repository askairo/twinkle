-- Config center + dictionary drill-in IA (task-config-center-dict-drawer).
-- Additive only: new directory + parent/title updates. V1–V15 / B* unchanged.
-- FE workspaceMenus remains the navigation UX source; this aligns role-menu admin tree.

INSERT INTO sys_menu
(menu_id,menu_name,parent_id,order_num,path,component,menu_type,visible,status,perms,is_frame,is_cache,icon,create_by,create_time,remark)
VALUES
(3303,'配置中心',0,8,'config-center',NULL,'M','0','0','',1,0,'edit','bootstrap',NOW(),'P-config-center group');

UPDATE sys_menu
SET menu_name = '字典管理',
    parent_id = 3303,
    order_num = 1,
    update_by = 'bootstrap',
    update_time = NOW(),
    remark = 'P-config-center: under 配置中心; values via FE type drill-in'
WHERE menu_id = 105;

UPDATE sys_menu
SET menu_name = '系统配置',
    parent_id = 3303,
    order_num = 2,
    update_by = 'bootstrap',
    update_time = NOW(),
    remark = 'P-config-center: renamed from 参数设置; under 配置中心'
WHERE menu_id = 106;
