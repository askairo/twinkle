-- Docs-driven minimal CRUD drill (memo). Additive only; V1-V13 unchanged.
-- No automatic grant to ordinary roles; no real people/credentials seeded.

CREATE TABLE biz_memo (
  id BIGINT NOT NULL AUTO_INCREMENT,
  title VARCHAR(200) NOT NULL,
  content VARCHAR(10000) NULL,
  owner_id BIGINT NOT NULL,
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
  KEY idx_memo_owner (owner_id, is_del, id),
  KEY idx_memo_created (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO sys_menu
(menu_id,menu_name,parent_id,order_num,path,component,menu_type,visible,status,perms,is_frame,is_cache,icon,create_by,create_time)
VALUES
(3200,'备忘',0,7,'memos','memo/index','C','0','0','memo:list',1,0,'book','bootstrap',NOW()),
(3201,'查看备忘',3200,1,'','','F','1','0','memo:query',1,0,'#','bootstrap',NOW()),
(3202,'新增备忘',3200,2,'','','F','1','0','memo:add',1,0,'#','bootstrap',NOW()),
(3203,'编辑备忘',3200,3,'','','F','1','0','memo:edit',1,0,'#','bootstrap',NOW()),
(3204,'删除备忘',3200,4,'','','F','1','0','memo:remove',1,0,'#','bootstrap',NOW());
