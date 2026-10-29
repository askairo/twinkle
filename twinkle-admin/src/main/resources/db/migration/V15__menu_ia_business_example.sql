-- Menu IA + business-example product surface (task-menu-ia-business-example).
-- Additive only: new directories + title/visibility/parent updates. V1–V14 / B* unchanged.
-- FE workspaceMenus remains the navigation UX source; this aligns role-menu admin tree.

-- Directory parents for locked IA groups (ids unused by V1–V14 workspace menus).
INSERT INTO sys_menu
(menu_id,menu_name,parent_id,order_num,path,component,menu_type,visible,status,perms,is_frame,is_cache,icon,create_by,create_time,remark)
VALUES
(3300,'流程',0,4,'workflow-group',NULL,'M','0','0','',1,0,'workflow','bootstrap',NOW(),'P-menu-ia flow group'),
(3301,'协作',0,5,'collab-group',NULL,'M','0','0','',1,0,'book','bootstrap',NOW(),'P-menu-ia collab group'),
(3302,'文件与报表',0,6,'files-group',NULL,'M','0','0','',1,0,'attachment','bootstrap',NOW(),'P-menu-ia files/reports group');

-- Hide retired demo application from role-menu trees (route/package may remain).
UPDATE sys_menu
SET menu_name = '通用申请（已下线导航）',
    visible = '1',
    order_num = 99,
    update_by = 'bootstrap',
    update_time = NOW(),
    remark = 'P-menu-ia: left product nav; BE demo package retained'
WHERE menu_id = 3000;

-- Product surface: business example (path/perms stay suppliers / supplier:* — tech debt).
UPDATE sys_menu
SET menu_name = '业务功能示例',
    parent_id = 0,
    order_num = 2,
    update_by = 'bootstrap',
    update_time = NOW(),
    remark = 'P-menu-ia: generalized sample; route /suppliers and supplier:* debt retained'
WHERE menu_id = 3100;

-- Flow group: only process definitions as visible child.
UPDATE sys_menu
SET menu_name = '流程定义',
    parent_id = 3300,
    order_num = 1,
    update_by = 'bootstrap',
    update_time = NOW()
WHERE menu_id = 3001;

UPDATE sys_menu
SET parent_id = 3300,
    order_num = 2,
    update_by = 'bootstrap',
    update_time = NOW()
WHERE menu_id = 3003;

-- Collaboration → memo.
UPDATE sys_menu
SET menu_name = '备忘',
    parent_id = 3301,
    order_num = 1,
    update_by = 'bootstrap',
    update_time = NOW()
WHERE menu_id = 3200;

-- Files & reports → file storage (exports center remains FE-gated; no sys_menu row historically).
UPDATE sys_menu
SET menu_name = '文件存储',
    parent_id = 3302,
    order_num = 1,
    update_by = 'bootstrap',
    update_time = NOW()
WHERE menu_id = 3002;
