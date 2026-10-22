-- Twinkle workspace entries. Engine management is an explicit privileged permission.
INSERT INTO sys_menu
(menu_id,menu_name,parent_id,order_num,path,component,menu_type,visible,status,perms,is_frame,is_cache,icon,create_by,create_time)
VALUES
(3000,'通用申请',0,3,'applications','demo/applications/index','C','0','0','',1,0,'workflow','bootstrap',NOW()),
(3001,'流程定义',0,4,'definitions','workflow/definitions/index','C','0','0','activiti:definition:manage',1,0,'workflow','bootstrap',NOW()),
(3002,'文件存储',0,5,'files','common/files/index','C','0','0','',1,0,'attachment','bootstrap',NOW()),
(3003,'引擎底层维护',3001,1,'','','F','1','0','activiti:engine:manage',1,0,'#','bootstrap',NOW());
