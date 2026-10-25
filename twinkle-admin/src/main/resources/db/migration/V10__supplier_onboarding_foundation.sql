-- Additive supplier admission foundation. Never execute alongside a duplicate feature script.
-- Existing migrations V1-V9, records, credentials and process versions remain unchanged.
CREATE TABLE biz_supplier (
  id BIGINT NOT NULL AUTO_INCREMENT,
  supplier_code VARCHAR(32) NOT NULL,
  supplier_name VARCHAR(200) NOT NULL,
  short_name VARCHAR(100) NULL,
  credit_code VARCHAR(18) NULL,
  address VARCHAR(500) NULL,
  approval_status VARCHAR(30) NOT NULL DEFAULT 'draft',
  applicant_id BIGINT NOT NULL,
  applicant_name VARCHAR(100) NOT NULL,
  revision BIGINT NOT NULL DEFAULT 0,
  create_id BIGINT NULL, create_by VARCHAR(64) NULL, create_name VARCHAR(100) NULL,
  create_time DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  update_id BIGINT NULL, update_by VARCHAR(64) NULL, update_name VARCHAR(100) NULL,
  update_time DATETIME(3) NULL,
  remark VARCHAR(1000) NULL, is_del INT NOT NULL DEFAULT 0,
  live_credit_code VARCHAR(18) GENERATED ALWAYS AS (CASE WHEN is_del=0 THEN credit_code ELSE NULL END) STORED,
  PRIMARY KEY (id), UNIQUE KEY uk_supplier_code (supplier_code),
  UNIQUE KEY uk_supplier_live_credit (live_credit_code),
  KEY idx_supplier_owner (applicant_id,is_del,id),
  KEY idx_supplier_status (approval_status,is_del,id),
  KEY idx_supplier_created (create_time),
  CONSTRAINT ck_supplier_status CHECK (approval_status IN ('draft','in_review','returned','approved'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE biz_supplier_contact (
  id BIGINT NOT NULL AUTO_INCREMENT, supplier_id BIGINT NOT NULL,
  name VARCHAR(100) NULL, phone VARCHAR(40) NULL, email VARCHAR(254) NULL,
  position VARCHAR(100) NULL, order_num INT NOT NULL DEFAULT 0,
  primary_contact BOOLEAN NOT NULL DEFAULT FALSE,
  create_id BIGINT NULL, create_by VARCHAR(64) NULL, create_name VARCHAR(100) NULL,
  create_time DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  update_id BIGINT NULL, update_by VARCHAR(64) NULL, update_name VARCHAR(100) NULL,
  update_time DATETIME(3) NULL,
  remark VARCHAR(1000) NULL, is_del INT NOT NULL DEFAULT 0,
  PRIMARY KEY (id), KEY idx_supplier_contact (supplier_id,is_del,order_num,id),
  CONSTRAINT fk_supplier_contact FOREIGN KEY (supplier_id) REFERENCES biz_supplier(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Reuse the system's optimistic sequence generator. No fixed account or credential is seeded.
INSERT INTO sys_code(name,code,is_del,create_by,create_time)
VALUES ('供应商编号','supplier',0,'bootstrap',NOW());
SET @supplier_code_id = LAST_INSERT_ID();
INSERT INTO sys_code_rule(code_id,type,template,serial_number,zero_padding,length,step,model,cycle,sort,is_del,create_by,create_time)
VALUES (@supplier_code_id,'10','SUP',0,0,3,1,'normal','not',1,0,'bootstrap',NOW()),
       (@supplier_code_id,'30','1',1,1,9,1,'normal','not',2,0,'bootstrap',NOW());

INSERT INTO sys_dict_type(dict_name,dict_type,status,create_by,create_time)
VALUES ('供应商准入状态','twinkle_supplier_status','0','bootstrap',NOW());
INSERT INTO sys_dict_data(dict_sort,dict_label,dict_value,dict_type,status,create_by,create_time)
VALUES (1,'草稿','draft','twinkle_supplier_status','0','bootstrap',NOW()),
       (2,'审批中','in_review','twinkle_supplier_status','0','bootstrap',NOW()),
       (3,'已退回','returned','twinkle_supplier_status','0','bootstrap',NOW()),
       (4,'已通过','approved','twinkle_supplier_status','0','bootstrap',NOW());

-- Dedicated supplier permission namespace; no automatic grant to existing ordinary roles.
INSERT INTO sys_menu
(menu_id,menu_name,parent_id,order_num,path,component,menu_type,visible,status,perms,is_frame,is_cache,icon,create_by,create_time)
VALUES
(3100,'供应商准入',0,6,'suppliers','supplier/index','C','0','0','supplier:list',1,0,'partner','bootstrap',NOW()),
(3101,'查看资料',3100,1,'','','F','1','0','supplier:query',1,0,'#','bootstrap',NOW()),
(3102,'新增草稿',3100,2,'','','F','1','0','supplier:add',1,0,'#','bootstrap',NOW()),
(3103,'编辑资料',3100,3,'','','F','1','0','supplier:edit',1,0,'#','bootstrap',NOW()),
(3104,'删除草稿',3100,4,'','','F','1','0','supplier:remove',1,0,'#','bootstrap',NOW()),
(3105,'提交审批',3100,5,'','','F','1','0','supplier:submit',1,0,'#','bootstrap',NOW()),
(3106,'办理审批',3100,6,'','','F','1','0','supplier:approve',1,0,'#','bootstrap',NOW()),
(3107,'下载资料',3100,7,'','','F','1','0','supplier:download',1,0,'#','bootstrap',NOW()),
(3108,'跨申请人查看',3100,8,'','','F','1','0','supplier:manage',1,0,'#','bootstrap',NOW());
