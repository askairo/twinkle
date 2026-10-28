-- Twinkle complete installation: final schema and generic seed data.
-- MySQL 9.7 / fixed Activiti 9.1.0-alpha.98 development baseline; not production-approved.
-- Use ONLY a new empty selected database. No database creation, reset or existing-data upgrade.
-- Do not use mysql --force: any SQL error must stop installation.
-- Engine DDL is derived from Activiti (Apache-2.0), not original Twinkle engine code.
-- See database/THIRD-PARTY-NOTICES.md and database/licenses/Apache-2.0.txt.
-- No users, passwords, business records or hand-written Flyway history are included.

SET NAMES utf8mb4;

CREATE TABLE `sys_dept` (
  dept_id bigint(20) not null auto_increment comment '部门id',
  parent_id bigint(20) default 0 comment '父部门id',
  ancestors varchar(50) default '' comment '祖级列表',
  dept_name varchar(30) default '' comment '部门名称',
  order_num int(4) default 0 comment '显示顺序',
  leader varchar(20) default null comment '负责人',
  phone varchar(11) default null comment '联系电话',
  email varchar(50) default null comment '邮箱',
  status char(1) default '0' comment '部门状态（0正常 1停用）',
  del_flag char(1) default '0' comment '删除标志（0代表存在 2代表删除）',
  create_by varchar(64) default '' comment '创建者',
  create_time datetime comment '创建时间',
  update_by varchar(64) default '' comment '更新者',
  update_time datetime comment '更新时间',
  primary key (dept_id),
  `create_id` BIGINT NULL,
  `create_name` VARCHAR(64) DEFAULT '',
  `update_id` BIGINT NULL,
  `update_name` VARCHAR(64) DEFAULT '',
  `remark` VARCHAR(500) NULL,
  `is_del` INT NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `sys_user` (
  user_id bigint(20) not null auto_increment comment '用户ID',
  dept_id bigint(20) default null comment '部门ID',
  user_name varchar(30) not null comment '用户账号',
  nick_name varchar(30) not null comment '用户昵称',
  user_type varchar(2) default '00' comment '用户类型（00系统用户）',
  email varchar(50) default '' comment '用户邮箱',
  phonenumber varchar(11) default '' comment '手机号码',
  sex char(1) default '0' comment '用户性别（0男 1女 2未知）',
  avatar varchar(100) default '' comment '头像地址',
  password varchar(100) default '' comment '密码',
  status char(1) default '0' comment '帐号状态（0正常 1停用）',
  del_flag char(1) default '0' comment '删除标志（0代表存在 2代表删除）',
  login_ip varchar(128) default '' comment '最后登录IP',
  login_date datetime comment '最后登录时间',
  create_by varchar(64) default '' comment '创建者',
  create_time datetime comment '创建时间',
  update_by varchar(64) default '' comment '更新者',
  update_time datetime comment '更新时间',
  remark varchar(500) default null comment '备注',
  primary key (user_id),
  `create_id` BIGINT NULL,
  `create_name` VARCHAR(64) DEFAULT '',
  `update_id` BIGINT NULL,
  `update_name` VARCHAR(64) DEFAULT '',
  `is_del` INT NOT NULL DEFAULT 0,
  leader_id BIGINT NULL,
  leader_name VARCHAR(64) NULL,
  pwd_time DATETIME NULL,
  history_pwd TEXT NULL,
  warehouse_code VARCHAR(64) NULL,
  supplier_code VARCHAR(64) NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `sys_post` (
  post_id bigint(20) not null auto_increment comment '岗位ID',
  post_code varchar(64) not null comment '岗位编码',
  post_name varchar(50) not null comment '岗位名称',
  post_sort int(4) not null comment '显示顺序',
  status char(1) not null comment '状态（0正常 1停用）',
  create_by varchar(64) default '' comment '创建者',
  create_time datetime comment '创建时间',
  update_by varchar(64) default '' comment '更新者',
  update_time datetime comment '更新时间',
  remark varchar(500) default null comment '备注',
  primary key (post_id),
  `create_id` BIGINT NULL,
  `create_name` VARCHAR(64) DEFAULT '',
  `update_id` BIGINT NULL,
  `update_name` VARCHAR(64) DEFAULT '',
  `is_del` INT NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `sys_role` (
  role_id bigint(20) not null auto_increment comment '角色ID',
  role_name varchar(30) not null comment '角色名称',
  role_key varchar(100) not null comment '角色权限字符串',
  role_sort int(4) not null comment '显示顺序',
  data_scope char(1) default '1' comment '数据范围（1：全部数据权限 2：自定数据权限 3：本部门数据权限 4：本部门及以下数据权限）',
  menu_check_strictly tinyint(1) default 1 comment '菜单树选择项是否关联显示',
  dept_check_strictly tinyint(1) default 1 comment '部门树选择项是否关联显示',
  status char(1) not null comment '角色状态（0正常 1停用）',
  del_flag char(1) default '0' comment '删除标志（0代表存在 2代表删除）',
  create_by varchar(64) default '' comment '创建者',
  create_time datetime comment '创建时间',
  update_by varchar(64) default '' comment '更新者',
  update_time datetime comment '更新时间',
  remark varchar(500) default null comment '备注',
  primary key (role_id),
  `create_id` BIGINT NULL,
  `create_name` VARCHAR(64) DEFAULT '',
  `update_id` BIGINT NULL,
  `update_name` VARCHAR(64) DEFAULT '',
  `is_del` INT NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `sys_menu` (
  menu_id bigint(20) not null auto_increment comment '菜单ID',
  menu_name varchar(50) not null comment '菜单名称',
  parent_id bigint(20) default 0 comment '父菜单ID',
  order_num int(4) default 0 comment '显示顺序',
  path varchar(200) default '' comment '路由地址',
  component varchar(255) default null comment '组件路径',
  query varchar(255) default null comment '路由参数',
  is_frame int(1) default 1 comment '是否为外链（0是 1否）',
  is_cache int(1) default 0 comment '是否缓存（0缓存 1不缓存）',
  menu_type char(1) default '' comment '菜单类型（M目录 C菜单 F按钮）',
  visible char(1) default 0 comment '菜单状态（0显示 1隐藏）',
  status char(1) default 0 comment '菜单状态（0正常 1停用）',
  perms varchar(100) default null comment '权限标识',
  icon varchar(100) default '#' comment '菜单图标',
  create_by varchar(64) default '' comment '创建者',
  create_time datetime comment '创建时间',
  update_by varchar(64) default '' comment '更新者',
  update_time datetime comment '更新时间',
  remark varchar(500) default '' comment '备注',
  primary key (menu_id),
  `create_id` BIGINT NULL,
  `create_name` VARCHAR(64) DEFAULT '',
  `update_id` BIGINT NULL,
  `update_name` VARCHAR(64) DEFAULT '',
  `is_del` INT NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `sys_user_role` (
  user_id bigint(20) not null comment '用户ID',
  role_id bigint(20) not null comment '角色ID',
  primary key(user_id, role_id),
  `create_id` BIGINT NULL,
  `create_by` VARCHAR(64) DEFAULT '',
  `create_name` VARCHAR(64) DEFAULT '',
  `create_time` DATETIME NULL,
  `update_id` BIGINT NULL,
  `update_by` VARCHAR(64) DEFAULT '',
  `update_name` VARCHAR(64) DEFAULT '',
  `update_time` DATETIME NULL,
  `remark` VARCHAR(500) NULL,
  `is_del` INT NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `sys_role_menu` (
  role_id bigint(20) not null comment '角色ID',
  menu_id bigint(20) not null comment '菜单ID',
  primary key(role_id, menu_id),
  `create_id` BIGINT NULL,
  `create_by` VARCHAR(64) DEFAULT '',
  `create_name` VARCHAR(64) DEFAULT '',
  `create_time` DATETIME NULL,
  `update_id` BIGINT NULL,
  `update_by` VARCHAR(64) DEFAULT '',
  `update_name` VARCHAR(64) DEFAULT '',
  `update_time` DATETIME NULL,
  `remark` VARCHAR(500) NULL,
  `is_del` INT NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `sys_role_dept` (
  role_id bigint(20) not null comment '角色ID',
  dept_id bigint(20) not null comment '部门ID',
  primary key(role_id, dept_id),
  `create_id` BIGINT NULL,
  `create_by` VARCHAR(64) DEFAULT '',
  `create_name` VARCHAR(64) DEFAULT '',
  `create_time` DATETIME NULL,
  `update_id` BIGINT NULL,
  `update_by` VARCHAR(64) DEFAULT '',
  `update_name` VARCHAR(64) DEFAULT '',
  `update_time` DATETIME NULL,
  `remark` VARCHAR(500) NULL,
  `is_del` INT NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `sys_user_post` (
  user_id bigint(20) not null comment '用户ID',
  post_id bigint(20) not null comment '岗位ID',
  primary key (user_id, post_id),
  `create_id` BIGINT NULL,
  `create_by` VARCHAR(64) DEFAULT '',
  `create_name` VARCHAR(64) DEFAULT '',
  `create_time` DATETIME NULL,
  `update_id` BIGINT NULL,
  `update_by` VARCHAR(64) DEFAULT '',
  `update_name` VARCHAR(64) DEFAULT '',
  `update_time` DATETIME NULL,
  `remark` VARCHAR(500) NULL,
  `is_del` INT NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `sys_oper_log` (
  oper_id bigint(20) not null auto_increment comment '日志主键',
  title varchar(50) default '' comment '模块标题',
  business_type int(2) default 0 comment '业务类型（0其它 1新增 2修改 3删除）',
  method varchar(200) default '' comment '方法名称',
  request_method varchar(10) default '' comment '请求方式',
  operator_type int(1) default 0 comment '操作类别（0其它 1后台用户 2手机端用户）',
  oper_name varchar(50) default '' comment '操作人员',
  dept_name varchar(50) default '' comment '部门名称',
  oper_url varchar(255) default '' comment '请求URL',
  oper_ip varchar(128) default '' comment '主机地址',
  oper_location varchar(255) default '' comment '操作地点',
  oper_param varchar(2000) default '' comment '请求参数',
  json_result varchar(2000) default '' comment '返回参数',
  status int(1) default 0 comment '操作状态（0正常 1异常）',
  error_msg varchar(2000) default '' comment '错误消息',
  oper_time datetime comment '操作时间',
  cost_time bigint(20) default 0 comment '消耗时间',
  primary key (oper_id),
  key idx_sys_oper_log_bt (business_type),
  key idx_sys_oper_log_s (status),
  key idx_sys_oper_log_ot (oper_time),
  `create_id` BIGINT NULL,
  `create_by` VARCHAR(64) DEFAULT '',
  `create_name` VARCHAR(64) DEFAULT '',
  `create_time` DATETIME NULL,
  `update_id` BIGINT NULL,
  `update_by` VARCHAR(64) DEFAULT '',
  `update_name` VARCHAR(64) DEFAULT '',
  `update_time` DATETIME NULL,
  `remark` VARCHAR(500) NULL,
  `is_del` INT NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `sys_dict_type` (
  dict_id bigint(20) not null auto_increment comment '字典主键',
  dict_name varchar(100) default '' comment '字典名称',
  dict_type varchar(100) default '' comment '字典类型',
  status char(1) default '0' comment '状态（0正常 1停用）',
  create_by varchar(64) default '' comment '创建者',
  create_time datetime comment '创建时间',
  update_by varchar(64) default '' comment '更新者',
  update_time datetime comment '更新时间',
  remark varchar(500) default null comment '备注',
  primary key (dict_id),
  unique (dict_type),
  `create_id` BIGINT NULL,
  `create_name` VARCHAR(64) DEFAULT '',
  `update_id` BIGINT NULL,
  `update_name` VARCHAR(64) DEFAULT '',
  `is_del` INT NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `sys_dict_data` (
  dict_code bigint(20) not null auto_increment comment '字典编码',
  dict_sort int(4) default 0 comment '字典排序',
  dict_label varchar(100) default '' comment '字典标签',
  dict_value varchar(100) default '' comment '字典键值',
  dict_type varchar(100) default '' comment '字典类型',
  css_class varchar(100) default null comment '样式属性（其他样式扩展）',
  list_class varchar(100) default null comment '表格回显样式',
  is_default char(1) default 'N' comment '是否默认（Y是 N否）',
  status char(1) default '0' comment '状态（0正常 1停用）',
  create_by varchar(64) default '' comment '创建者',
  create_time datetime comment '创建时间',
  update_by varchar(64) default '' comment '更新者',
  update_time datetime comment '更新时间',
  remark varchar(500) default null comment '备注',
  primary key (dict_code),
  `create_id` BIGINT NULL,
  `create_name` VARCHAR(64) DEFAULT '',
  `update_id` BIGINT NULL,
  `update_name` VARCHAR(64) DEFAULT '',
  `is_del` INT NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `sys_config` (
  config_id int(5) not null auto_increment comment '参数主键',
  config_name varchar(100) default '' comment '参数名称',
  config_key varchar(100) default '' comment '参数键名',
  config_value varchar(500) default '' comment '参数键值',
  config_type char(1) default 'N' comment '系统内置（Y是 N否）',
  create_by varchar(64) default '' comment '创建者',
  create_time datetime comment '创建时间',
  update_by varchar(64) default '' comment '更新者',
  update_time datetime comment '更新时间',
  remark varchar(500) default null comment '备注',
  primary key (config_id),
  `create_id` BIGINT NULL,
  `create_name` VARCHAR(64) DEFAULT '',
  `update_id` BIGINT NULL,
  `update_name` VARCHAR(64) DEFAULT '',
  `is_del` INT NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `sys_logininfor` (
  info_id bigint(20) not null auto_increment comment '访问ID',
  user_name varchar(50) default '' comment '用户账号',
  ipaddr varchar(128) default '' comment '登录IP地址',
  login_location varchar(255) default '' comment '登录地点',
  browser varchar(50) default '' comment '浏览器类型',
  os varchar(50) default '' comment '操作系统',
  status char(1) default '0' comment '登录状态（0成功 1失败）',
  msg varchar(255) default '' comment '提示消息',
  login_time datetime comment '访问时间',
  primary key (info_id),
  key idx_sys_logininfor_s (status),
  key idx_sys_logininfor_lt (login_time),
  `create_id` BIGINT NULL,
  `create_by` VARCHAR(64) DEFAULT '',
  `create_name` VARCHAR(64) DEFAULT '',
  `create_time` DATETIME NULL,
  `update_id` BIGINT NULL,
  `update_by` VARCHAR(64) DEFAULT '',
  `update_name` VARCHAR(64) DEFAULT '',
  `update_time` DATETIME NULL,
  `remark` VARCHAR(500) NULL,
  `is_del` INT NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `sys_job` (
  job_id bigint(20) not null auto_increment comment '任务ID',
  job_name varchar(64) default '' comment '任务名称',
  job_group varchar(64) default 'DEFAULT' comment '任务组名',
  invoke_target varchar(500) not null comment '调用目标字符串',
  cron_expression varchar(255) default '' comment 'cron执行表达式',
  misfire_policy varchar(20) default '3' comment '计划执行错误策略（1立即执行 2执行一次 3放弃执行）',
  concurrent char(1) default '1' comment '是否并发执行（0允许 1禁止）',
  status char(1) default '0' comment '状态（0正常 1暂停）',
  create_by varchar(64) default '' comment '创建者',
  create_time datetime comment '创建时间',
  update_by varchar(64) default '' comment '更新者',
  update_time datetime comment '更新时间',
  remark varchar(500) default '' comment '备注信息',
  primary key (job_id, job_name, job_group),
  `create_id` BIGINT NULL,
  `create_name` VARCHAR(64) DEFAULT '',
  `update_id` BIGINT NULL,
  `update_name` VARCHAR(64) DEFAULT '',
  `is_del` INT NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `sys_job_log` (
  job_log_id bigint(20) not null auto_increment comment '任务日志ID',
  job_name varchar(64) not null comment '任务名称',
  job_group varchar(64) not null comment '任务组名',
  invoke_target varchar(500) not null comment '调用目标字符串',
  job_message varchar(500) comment '日志信息',
  status char(1) default '0' comment '执行状态（0正常 1失败）',
  exception_info varchar(2000) default '' comment '异常信息',
  create_time datetime comment '创建时间',
  primary key (job_log_id),
  `create_id` BIGINT NULL,
  `create_by` VARCHAR(64) DEFAULT '',
  `create_name` VARCHAR(64) DEFAULT '',
  `update_id` BIGINT NULL,
  `update_by` VARCHAR(64) DEFAULT '',
  `update_name` VARCHAR(64) DEFAULT '',
  `update_time` DATETIME NULL,
  `remark` VARCHAR(500) NULL,
  `is_del` INT NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `sys_notice` (
  notice_id int(4) not null auto_increment comment '公告ID',
  notice_title varchar(50) not null comment '公告标题',
  notice_type char(1) not null comment '公告类型（1通知 2公告）',
  notice_content longblob default null comment '公告内容',
  status char(1) default '0' comment '公告状态（0正常 1关闭）',
  create_by varchar(64) default '' comment '创建者',
  create_time datetime comment '创建时间',
  update_by varchar(64) default '' comment '更新者',
  update_time datetime comment '更新时间',
  remark varchar(255) default null comment '备注',
  primary key (notice_id),
  `create_id` BIGINT NULL,
  `create_name` VARCHAR(64) DEFAULT '',
  `update_id` BIGINT NULL,
  `update_name` VARCHAR(64) DEFAULT '',
  `is_del` INT NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `act_workflow_formdata` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `business_key` VARCHAR(255) NULL,
  `form_key` VARCHAR(255) NULL,
  `control_id` VARCHAR(255) NULL,
  `control_name` VARCHAR(255) NULL,
  `control_value` VARCHAR(255) NULL,
  `task_node_name` VARCHAR(255) NULL,
  `create_name` VARCHAR(255) NULL,
  `create_id` BIGINT NULL,
  `create_by` VARCHAR(64) DEFAULT '',
  `create_time` DATETIME NULL,
  `update_id` BIGINT NULL,
  `update_by` VARCHAR(64) DEFAULT '',
  `update_name` VARCHAR(64) DEFAULT '',
  `update_time` DATETIME NULL,
  `remark` VARCHAR(500) NULL,
  `is_del` INT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `biz_workflow` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `proc_inst_id` VARCHAR(255) NULL,
  `biz_id` BIGINT NULL,
  `biz_model` VARCHAR(255) NULL,
  `current_node_name` VARCHAR(255) NULL,
  `current_node_key` VARCHAR(255) NULL,
  `applicant` VARCHAR(255) NULL,
  `applicant_name` VARCHAR(255) NULL,
  `applicant_id` BIGINT NULL,
  `apply_dept` VARCHAR(255) NULL,
  `apply_time` DATETIME NULL,
  `approver_by` VARCHAR(2048) NULL,
  `approver_name` VARCHAR(2048) NULL,
  `approver_id` VARCHAR(2048) NULL,
  `approved_by` VARCHAR(255) NULL,
  `approved_name` VARCHAR(255) NULL,
  `approved_id` BIGINT NULL,
  `approved_time` DATETIME NULL,
  `invalid_id` BIGINT NULL,
  `invalid_by` VARCHAR(255) NULL,
  `invalid_name` VARCHAR(255) NULL,
  `invalid_time` DATETIME NULL,
  `workflow_status` INT NULL,
  `update_id` BIGINT NULL,
  `update_by` VARCHAR(255) NULL,
  `update_name` VARCHAR(255) NULL,
  `update_time` DATETIME NULL,
  `remark` VARCHAR(255) NULL,
  `is_del` INT NOT NULL DEFAULT 0,
  `create_id` BIGINT NULL,
  `create_by` VARCHAR(64) DEFAULT '',
  `create_name` VARCHAR(64) DEFAULT '',
  `create_time` DATETIME NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY uk_workflow_biz (biz_model,biz_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `biz_workflow_approval_record` (
  `biz_id` BIGINT NULL,
  `biz_model` VARCHAR(255) NULL,
  `proc_inst_id` VARCHAR(255) NULL,
  `task_id` VARCHAR(255) NULL,
  `task_key` VARCHAR(255) NULL,
  `task_name` VARCHAR(255) NULL,
  `approved_time` DATETIME NULL,
  `approver` VARCHAR(255) NULL,
  `relate_order_no` VARCHAR(255) NULL,
  `variables` TEXT NULL,
  `remark` VARCHAR(255) NULL,
  `is_del` INT NOT NULL DEFAULT 0,
  `create_time` DATETIME NULL,
  `create_id` BIGINT NULL,
  `create_by` VARCHAR(64) DEFAULT '',
  `create_name` VARCHAR(64) DEFAULT '',
  `update_id` BIGINT NULL,
  `update_by` VARCHAR(64) DEFAULT '',
  `update_name` VARCHAR(64) DEFAULT '',
  `update_time` DATETIME NULL,
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `biz_common_attachment` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `biz_id` BIGINT NULL,
  `biz_model` VARCHAR(255) NULL,
  `biz_type` VARCHAR(255) NULL,
  `file_id` VARCHAR(255) NULL,
  `file_name` VARCHAR(255) NULL,
  `file_type` VARCHAR(255) NULL,
  `create_time` DATETIME NULL,
  `update_time` DATETIME NULL,
  `create_id` BIGINT NULL,
  `create_by` VARCHAR(64) DEFAULT '',
  `create_name` VARCHAR(64) DEFAULT '',
  `update_id` BIGINT NULL,
  `update_by` VARCHAR(64) DEFAULT '',
  `update_name` VARCHAR(64) DEFAULT '',
  `remark` VARCHAR(500) NULL,
  `is_del` INT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `biz_exchange_rate` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `currency` VARCHAR(255) NULL,
  `exchange_rate` DECIMAL(20,6) NULL,
  `remark` VARCHAR(255) NULL,
  `create_id` BIGINT NULL,
  `create_by` VARCHAR(64) DEFAULT '',
  `create_name` VARCHAR(64) DEFAULT '',
  `create_time` DATETIME NULL,
  `update_id` BIGINT NULL,
  `update_by` VARCHAR(64) DEFAULT '',
  `update_name` VARCHAR(64) DEFAULT '',
  `update_time` DATETIME NULL,
  `is_del` INT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `biz_report_task` (
  `report_num` VARCHAR(255) NULL,
  `report_name` VARCHAR(255) NULL,
  `biz_model` VARCHAR(255) NULL,
  `status` VARCHAR(255) NULL,
  `file_id` VARCHAR(255) NULL,
  `file_name` VARCHAR(255) NULL,
  `file_type` VARCHAR(255) NULL,
  `tc` BIGINT NULL,
  `create_id` BIGINT NULL,
  `create_by` VARCHAR(64) DEFAULT '',
  `create_name` VARCHAR(64) DEFAULT '',
  `create_time` DATETIME NULL,
  `update_id` BIGINT NULL,
  `update_by` VARCHAR(64) DEFAULT '',
  `update_name` VARCHAR(64) DEFAULT '',
  `update_time` DATETIME NULL,
  `remark` VARCHAR(500) NULL,
  `is_del` INT NOT NULL DEFAULT 0,
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `biz_syn_record` (
  `biz_id` BIGINT NULL,
  `biz_model` VARCHAR(255) NULL,
  `serialized_biz_object` VARCHAR(255) NULL,
  `target_system` VARCHAR(255) NULL,
  `api_path` VARCHAR(255) NULL,
  `operate_type` INT NULL,
  `status` INT NULL,
  `data` VARCHAR(255) NULL,
  `result` TEXT NULL,
  `msg` VARCHAR(255) NULL,
  `syn_times` BIGINT NULL,
  `create_id` BIGINT NULL,
  `create_by` VARCHAR(64) DEFAULT '',
  `create_name` VARCHAR(64) DEFAULT '',
  `create_time` DATETIME NULL,
  `update_id` BIGINT NULL,
  `update_by` VARCHAR(64) DEFAULT '',
  `update_name` VARCHAR(64) DEFAULT '',
  `update_time` DATETIME NULL,
  `remark` VARCHAR(500) NULL,
  `is_del` INT NOT NULL DEFAULT 0,
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `biz_common_tag` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `biz_id` BIGINT NULL,
  `biz_key` VARCHAR(255) NULL,
  `biz_model` VARCHAR(255) NULL,
  `biz_column` VARCHAR(255) NULL,
  `tag` VARCHAR(255) NULL,
  `create_id` BIGINT NULL,
  `create_by` VARCHAR(64) DEFAULT '',
  `create_name` VARCHAR(64) DEFAULT '',
  `create_time` DATETIME NULL,
  `update_id` BIGINT NULL,
  `update_by` VARCHAR(64) DEFAULT '',
  `update_name` VARCHAR(64) DEFAULT '',
  `update_time` DATETIME NULL,
  `remark` VARCHAR(500) NULL,
  `is_del` INT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `biz_operation_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `biz_id` BIGINT NULL,
  `biz_model` VARCHAR(255) NULL,
  `operate_type` INT NULL,
  `operator` VARCHAR(255) NULL,
  `operator_id` BIGINT NULL,
  `operator_name` VARCHAR(255) NULL,
  `operate_time` DATETIME NULL,
  `content` TEXT NULL,
  `is_del` INT NOT NULL DEFAULT 0,
  `create_id` BIGINT NULL,
  `create_by` VARCHAR(64) DEFAULT '',
  `create_name` VARCHAR(64) DEFAULT '',
  `create_time` DATETIME NULL,
  `update_id` BIGINT NULL,
  `update_by` VARCHAR(64) DEFAULT '',
  `update_name` VARCHAR(64) DEFAULT '',
  `update_time` DATETIME NULL,
  `remark` VARCHAR(500) NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `sys_common_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `search` VARCHAR(255) NULL,
  `biz_model` VARCHAR(255) NULL,
  `level` VARCHAR(255) NULL,
  `content` TEXT NULL,
  `exception` VARCHAR(255) NULL,
  `update_time` DATETIME NULL,
  `create_time` DATETIME NULL,
  `create_id` BIGINT NULL,
  `create_by` VARCHAR(64) DEFAULT '',
  `create_name` VARCHAR(64) DEFAULT '',
  `update_id` BIGINT NULL,
  `update_by` VARCHAR(64) DEFAULT '',
  `update_name` VARCHAR(64) DEFAULT '',
  `remark` VARCHAR(500) NULL,
  `is_del` INT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `sys_email_send_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `message_id` VARCHAR(255) NULL,
  `biz_id` BIGINT NULL,
  `biz_model` VARCHAR(255) NULL,
  `subject` VARCHAR(255) NULL,
  `content` TEXT NULL,
  `sender` VARCHAR(255) NULL,
  `recipient` VARCHAR(255) NULL,
  `cc` VARCHAR(255) NULL,
  `bcc` VARCHAR(255) NULL,
  `status` INT NULL,
  `error_msg` VARCHAR(255) NULL,
  `create_id` BIGINT NULL,
  `create_by` VARCHAR(64) DEFAULT '',
  `create_name` VARCHAR(64) DEFAULT '',
  `create_time` DATETIME NULL,
  `update_id` BIGINT NULL,
  `update_by` VARCHAR(64) DEFAULT '',
  `update_name` VARCHAR(64) DEFAULT '',
  `update_time` DATETIME NULL,
  `remark` VARCHAR(500) NULL,
  `is_del` INT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `sys_file_upload_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `file_id` VARCHAR(255) NULL,
  `file_name` VARCHAR(255) NULL,
  `bucket_name` VARCHAR(255) NULL,
  `is_del` INT NOT NULL DEFAULT 0,
  `content_type` TEXT NULL,
  `create_id` BIGINT NULL,
  `create_by` VARCHAR(64) DEFAULT '',
  `create_name` VARCHAR(64) DEFAULT '',
  `create_time` DATETIME NULL,
  `update_id` BIGINT NULL,
  `update_by` VARCHAR(64) DEFAULT '',
  `update_name` VARCHAR(64) DEFAULT '',
  `update_time` DATETIME NULL,
  `remark` VARCHAR(500) NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY uk_file_id (file_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `sys_request_record` (
  `function_code` VARCHAR(255) NULL,
  `source_system` VARCHAR(255) NULL,
  `target_system` VARCHAR(255) NULL,
  `status` INT NULL,
  `data` VARCHAR(255) NULL,
  `result` TEXT NULL,
  `request_id` TEXT NULL,
  `create_id` BIGINT NULL,
  `create_by` VARCHAR(64) DEFAULT '',
  `create_name` VARCHAR(64) DEFAULT '',
  `create_time` DATETIME NULL,
  `update_id` BIGINT NULL,
  `update_by` VARCHAR(64) DEFAULT '',
  `update_name` VARCHAR(64) DEFAULT '',
  `update_time` DATETIME NULL,
  `remark` VARCHAR(500) NULL,
  `is_del` INT NOT NULL DEFAULT 0,
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `sys_code` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(255) NULL,
  `code` VARCHAR(255) NULL,
  `is_del` INT NOT NULL DEFAULT 0,
  `create_id` BIGINT NULL,
  `create_name` VARCHAR(255) NULL,
  `update_id` BIGINT NULL,
  `update_name` VARCHAR(255) NULL,
  `create_by` VARCHAR(64) DEFAULT '',
  `create_time` DATETIME NULL,
  `update_by` VARCHAR(64) DEFAULT '',
  `update_time` DATETIME NULL,
  `remark` VARCHAR(500) NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `sys_code_rule` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `code_id` BIGINT NULL,
  `type` VARCHAR(255) NULL,
  `template` VARCHAR(255) NULL,
  `serial_number` BIGINT NULL,
  `zero_padding` INT NULL,
  `length` INT NULL,
  `step` INT NULL,
  `model` VARCHAR(255) NULL,
  `cycle` VARCHAR(255) NULL,
  `cur_date` DATETIME NULL,
  `sort` INT NULL,
  `create_id` BIGINT NULL,
  `create_by` VARCHAR(64) DEFAULT '',
  `create_name` VARCHAR(64) DEFAULT '',
  `create_time` DATETIME NULL,
  `update_id` BIGINT NULL,
  `update_by` VARCHAR(64) DEFAULT '',
  `update_name` VARCHAR(64) DEFAULT '',
  `update_time` DATETIME NULL,
  `remark` VARCHAR(500) NULL,
  `is_del` INT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `sys_role_column` (
  `role_id` BIGINT NULL,
  `permission_column` VARCHAR(255) NULL,
  `create_id` BIGINT NULL,
  `create_by` VARCHAR(64) DEFAULT '',
  `create_name` VARCHAR(64) DEFAULT '',
  `create_time` DATETIME NULL,
  `update_id` BIGINT NULL,
  `update_by` VARCHAR(64) DEFAULT '',
  `update_name` VARCHAR(64) DEFAULT '',
  `update_time` DATETIME NULL,
  `remark` VARCHAR(500) NULL,
  `is_del` INT NOT NULL DEFAULT 0,
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `sys_user_dingtalk` (
  `user_id` BIGINT NULL,
  `dingtalk_user_id` VARCHAR(255) NULL,
  `create_id` BIGINT NULL,
  `create_by` VARCHAR(64) DEFAULT '',
  `create_name` VARCHAR(64) DEFAULT '',
  `create_time` DATETIME NULL,
  `update_id` BIGINT NULL,
  `update_by` VARCHAR(64) DEFAULT '',
  `update_name` VARCHAR(64) DEFAULT '',
  `update_time` DATETIME NULL,
  `remark` VARCHAR(500) NULL,
  `is_del` INT NOT NULL DEFAULT 0,
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `sys_user_platform_store` (
  `platform_store_id` VARCHAR(255) NULL,
  `create_id` BIGINT NULL,
  `create_by` VARCHAR(64) DEFAULT '',
  `create_name` VARCHAR(64) DEFAULT '',
  `create_time` DATETIME NULL,
  `update_id` BIGINT NULL,
  `update_by` VARCHAR(64) DEFAULT '',
  `update_name` VARCHAR(64) DEFAULT '',
  `update_time` DATETIME NULL,
  `remark` VARCHAR(500) NULL,
  `is_del` INT NOT NULL DEFAULT 0,
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`id`),
  `user_id` BIGINT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `sys_user_supplier` (
  `user_id` BIGINT NULL,
  `user_name` BIGINT NULL,
  `supplier_code` VARCHAR(255) NULL,
  `supplier_name` VARCHAR(255) NULL,
  `supplier_nature` VARCHAR(255) NULL,
  `create_id` BIGINT NULL,
  `create_by` VARCHAR(64) DEFAULT '',
  `create_name` VARCHAR(64) DEFAULT '',
  `create_time` DATETIME NULL,
  `update_id` BIGINT NULL,
  `update_by` VARCHAR(64) DEFAULT '',
  `update_name` VARCHAR(64) DEFAULT '',
  `update_time` DATETIME NULL,
  `remark` VARCHAR(500) NULL,
  `is_del` INT NOT NULL DEFAULT 0,
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `sys_user_extend_property` (
  `type` VARCHAR(255) NULL,
  `value` VARCHAR(255) NULL,
  `create_id` BIGINT NULL,
  `create_by` VARCHAR(64) DEFAULT '',
  `create_name` VARCHAR(64) DEFAULT '',
  `create_time` DATETIME NULL,
  `update_id` BIGINT NULL,
  `update_by` VARCHAR(64) DEFAULT '',
  `update_name` VARCHAR(64) DEFAULT '',
  `update_time` DATETIME NULL,
  `remark` VARCHAR(500) NULL,
  `is_del` INT NOT NULL DEFAULT 0,
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`id`),
  `user_id` BIGINT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `sys_user_handover` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `handover_from` BIGINT NULL,
  `handover_to` BIGINT NULL,
  `create_id` BIGINT NULL,
  `create_by` VARCHAR(64) DEFAULT '',
  `create_name` VARCHAR(64) DEFAULT '',
  `create_time` DATETIME NULL,
  `update_id` BIGINT NULL,
  `update_by` VARCHAR(64) DEFAULT '',
  `update_name` VARCHAR(64) DEFAULT '',
  `update_time` DATETIME NULL,
  `remark` VARCHAR(500) NULL,
  `is_del` INT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `biz_application` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `title` VARCHAR(200) NOT NULL,
  `content` TEXT NULL,
  `status` VARCHAR(32) NOT NULL DEFAULT 'draft',
  `applicant_id` BIGINT NOT NULL,
  `reviewer` VARCHAR(64) NULL,
  `approver` VARCHAR(64) NULL,
  `skip_review` TINYINT(1) NOT NULL DEFAULT 0,
  `create_id` BIGINT NULL,
  `create_by` VARCHAR(64) DEFAULT '',
  `create_name` VARCHAR(64) DEFAULT '',
  `create_time` DATETIME NULL,
  `update_id` BIGINT NULL,
  `update_by` VARCHAR(64) DEFAULT '',
  `update_name` VARCHAR(64) DEFAULT '',
  `update_time` DATETIME NULL,
  `remark` VARCHAR(500) NULL,
  `is_del` INT NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  review_mode VARCHAR(10) NOT NULL DEFAULT 'single' COMMENT 'single/all/any review mode',
  approval_mode VARCHAR(10) NOT NULL DEFAULT 'single' COMMENT 'single/all/any final approval mode',
  reviewer_list TEXT NULL COMMENT 'Validated ordered account list JSON; null falls back to reviewer',
  approver_list TEXT NULL COMMENT 'Validated ordered account list JSON; null falls back to approver'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `ACT_GE_PROPERTY` (
  NAME_ varchar(64),
  VALUE_ varchar(300),
  REV_ integer,
  primary key (NAME_)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE utf8_bin;

CREATE TABLE `ACT_RE_DEPLOYMENT` (
  ID_ varchar(64),
  NAME_ varchar(255),
  CATEGORY_ varchar(255),
  KEY_ varchar(255),
  TENANT_ID_ varchar(255) default '',
  DEPLOY_TIME_ timestamp(3) NULL,
  ENGINE_VERSION_ varchar(255),
  VERSION_ integer default 1,
  PROJECT_RELEASE_VERSION_ varchar(255),
  primary key (ID_)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE utf8_bin;

CREATE TABLE `ACT_RE_PROCDEF` (
  ID_ varchar(64) not null,
  REV_ integer,
  CATEGORY_ varchar(255),
  NAME_ varchar(255),
  KEY_ varchar(255) not null,
  VERSION_ integer not null,
  DEPLOYMENT_ID_ varchar(64),
  RESOURCE_NAME_ varchar(4000),
  DGRM_RESOURCE_NAME_ varchar(4000),
  DESCRIPTION_ varchar(4000),
  HAS_START_FORM_KEY_ TINYINT,
  HAS_GRAPHICAL_NOTATION_ TINYINT,
  SUSPENSION_STATE_ integer,
  TENANT_ID_ varchar(255) default '',
  ENGINE_VERSION_ varchar(255),
  APP_VERSION_ integer,
  primary key (ID_),
  constraint ACT_UNIQ_PROCDEF unique (KEY_,VERSION_, TENANT_ID_),
  KEY ACT_IDX_RE_PROCDEF_DEPLOYMENT_ID (DEPLOYMENT_ID_ ASC, ID_ ASC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE utf8_bin;

CREATE TABLE `ACT_EVT_LOG` (
  LOG_NR_ bigint auto_increment,
  TYPE_ varchar(64),
  PROC_DEF_ID_ varchar(64),
  PROC_INST_ID_ varchar(64),
  EXECUTION_ID_ varchar(64),
  TASK_ID_ varchar(64),
  TIME_STAMP_ timestamp(3) not null,
  USER_ID_ varchar(255),
  DATA_ LONGBLOB,
  LOCK_OWNER_ varchar(255),
  LOCK_TIME_ timestamp(3) null,
  IS_PROCESSED_ tinyint default 0,
  primary key (LOG_NR_)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE utf8_bin;

CREATE TABLE `ACT_HI_PROCINST` (
  ID_ varchar(64) not null,
  PROC_INST_ID_ varchar(64) not null,
  BUSINESS_KEY_ varchar(255),
  PROC_DEF_ID_ varchar(64) not null,
  START_TIME_ datetime(3) not null,
  END_TIME_ datetime(3),
  DURATION_ bigint,
  START_USER_ID_ varchar(255),
  START_ACT_ID_ varchar(255),
  END_ACT_ID_ varchar(255),
  SUPER_PROCESS_INSTANCE_ID_ varchar(64),
  DELETE_REASON_ varchar(4000),
  TENANT_ID_ varchar(255) default '',
  NAME_ varchar(255),
  primary key (ID_),
  unique (PROC_INST_ID_),
  KEY ACT_IDX_HI_PRO_INST_END (END_TIME_),
  KEY ACT_IDX_HI_PRO_I_BUSKEY (BUSINESS_KEY_)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE utf8_bin;

CREATE TABLE `ACT_HI_ACTINST` (
  ID_ varchar(64) not null,
  PROC_DEF_ID_ varchar(64) not null,
  PROC_INST_ID_ varchar(64) not null,
  EXECUTION_ID_ varchar(64) not null,
  ACT_ID_ varchar(255) not null,
  TASK_ID_ varchar(64),
  CALL_PROC_INST_ID_ varchar(64),
  ACT_NAME_ varchar(255),
  ACT_TYPE_ varchar(255) not null,
  ASSIGNEE_ varchar(255),
  START_TIME_ datetime(3) not null,
  END_TIME_ datetime(3),
  DURATION_ bigint,
  DELETE_REASON_ varchar(4000),
  TENANT_ID_ varchar(255) default '',
  primary key (ID_),
  KEY ACT_IDX_HI_ACT_INST_START (START_TIME_),
  KEY ACT_IDX_HI_ACT_INST_END (END_TIME_),
  KEY ACT_IDX_HI_ACT_INST_PROCINST (PROC_INST_ID_, ACT_ID_),
  KEY ACT_IDX_HI_ACT_INST_EXEC (EXECUTION_ID_, ACT_ID_)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE utf8_bin;

CREATE TABLE `ACT_HI_TASKINST` (
  ID_ varchar(64) not null,
  PROC_DEF_ID_ varchar(64),
  TASK_DEF_KEY_ varchar(255),
  PROC_INST_ID_ varchar(64),
  EXECUTION_ID_ varchar(64),
  NAME_ varchar(255),
  PARENT_TASK_ID_ varchar(64),
  DESCRIPTION_ varchar(4000),
  OWNER_ varchar(255),
  ASSIGNEE_ varchar(255),
  START_TIME_ datetime(3) not null,
  CLAIM_TIME_ datetime(3),
  END_TIME_ datetime(3),
  DURATION_ bigint,
  DELETE_REASON_ varchar(4000),
  PRIORITY_ integer,
  DUE_DATE_ datetime(3),
  FORM_KEY_ varchar(255),
  CATEGORY_ varchar(255),
  TENANT_ID_ varchar(255) default '',
  primary key (ID_),
  KEY ACT_IDX_HI_TASK_INST_PROCINST (PROC_INST_ID_)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE utf8_bin;

CREATE TABLE `ACT_HI_VARINST` (
  ID_ varchar(64) not null,
  PROC_INST_ID_ varchar(64),
  EXECUTION_ID_ varchar(64),
  TASK_ID_ varchar(64),
  NAME_ varchar(255) not null,
  VAR_TYPE_ varchar(100),
  REV_ integer,
  BYTEARRAY_ID_ varchar(64),
  DOUBLE_ double,
  LONG_ bigint,
  TEXT_ varchar(4000),
  TEXT2_ varchar(4000),
  CREATE_TIME_ datetime(3),
  LAST_UPDATED_TIME_ datetime(3),
  primary key (ID_),
  KEY ACT_IDX_HI_PROCVAR_PROC_INST (PROC_INST_ID_),
  KEY ACT_IDX_HI_PROCVAR_NAME_TYPE (NAME_, VAR_TYPE_),
  KEY ACT_IDX_HI_PROCVAR_TASK_ID (TASK_ID_)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE utf8_bin;

CREATE TABLE `ACT_HI_DETAIL` (
  ID_ varchar(64) not null,
  TYPE_ varchar(255) not null,
  PROC_INST_ID_ varchar(64),
  EXECUTION_ID_ varchar(64),
  TASK_ID_ varchar(64),
  ACT_INST_ID_ varchar(64),
  NAME_ varchar(255) not null,
  VAR_TYPE_ varchar(255),
  REV_ integer,
  TIME_ datetime(3) not null,
  BYTEARRAY_ID_ varchar(64),
  DOUBLE_ double,
  LONG_ bigint,
  TEXT_ varchar(4000),
  TEXT2_ varchar(4000),
  primary key (ID_),
  KEY ACT_IDX_HI_DETAIL_PROC_INST (PROC_INST_ID_),
  KEY ACT_IDX_HI_DETAIL_ACT_INST (ACT_INST_ID_),
  KEY ACT_IDX_HI_DETAIL_TIME (TIME_),
  KEY ACT_IDX_HI_DETAIL_NAME (NAME_),
  KEY ACT_IDX_HI_DETAIL_TASK_ID (TASK_ID_)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE utf8_bin;

CREATE TABLE `ACT_HI_COMMENT` (
  ID_ varchar(64) not null,
  TYPE_ varchar(255),
  TIME_ datetime(3) not null,
  USER_ID_ varchar(255),
  TASK_ID_ varchar(64),
  PROC_INST_ID_ varchar(64),
  ACTION_ varchar(255),
  MESSAGE_ varchar(4000),
  FULL_MSG_ LONGBLOB,
  primary key (ID_)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE utf8_bin;

CREATE TABLE `ACT_HI_ATTACHMENT` (
  ID_ varchar(64) not null,
  REV_ integer,
  USER_ID_ varchar(255),
  NAME_ varchar(255),
  DESCRIPTION_ varchar(4000),
  TYPE_ varchar(255),
  TASK_ID_ varchar(64),
  PROC_INST_ID_ varchar(64),
  URL_ varchar(4000),
  CONTENT_ID_ varchar(64),
  TIME_ datetime(3),
  primary key (ID_)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE utf8_bin;

CREATE TABLE `ACT_HI_IDENTITYLINK` (
  ID_ varchar(64),
  GROUP_ID_ varchar(255),
  TYPE_ varchar(255),
  USER_ID_ varchar(255),
  TASK_ID_ varchar(64),
  PROC_INST_ID_ varchar(64),
  primary key (ID_),
  KEY ACT_IDX_HI_IDENT_LNK_USER (USER_ID_),
  KEY ACT_IDX_HI_IDENT_LNK_TASK (TASK_ID_),
  KEY ACT_IDX_HI_IDENT_LNK_PROCINST (PROC_INST_ID_),
  DETAILS_ LONGBLOB
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE utf8_bin;

CREATE TABLE `biz_supplier` (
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
  live_credit_code VARCHAR(18) GENERATED ALWAYS AS (CASE WHEN is_del=0 THEN credit_code ELSE NULL END) STORED,
  PRIMARY KEY (id),
  UNIQUE KEY uk_supplier_code (supplier_code),
  UNIQUE KEY uk_supplier_live_credit (live_credit_code),
  KEY idx_supplier_owner (applicant_id,is_del,id),
  KEY idx_supplier_status (approval_status,is_del,id),
  KEY idx_supplier_created (create_time),
  CONSTRAINT ck_supplier_status CHECK (approval_status IN ('draft','in_review','returned','approved')),
  create_request_key VARCHAR(36) NULL,
  create_request_hash VARCHAR(64) NULL,
  UNIQUE KEY uk_supplier_creation_request (applicant_id,create_request_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `biz_supplier_contact` (
  id BIGINT NOT NULL AUTO_INCREMENT,
  supplier_id BIGINT NOT NULL,
  name VARCHAR(100) NULL,
  phone VARCHAR(40) NULL,
  email VARCHAR(254) NULL,
  position VARCHAR(100) NULL,
  order_num INT NOT NULL DEFAULT 0,
  primary_contact BOOLEAN NOT NULL DEFAULT FALSE,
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
  KEY idx_supplier_contact (supplier_id,is_del,order_num,id),
  CONSTRAINT fk_supplier_contact FOREIGN KEY (supplier_id) REFERENCES biz_supplier(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `ACT_GE_BYTEARRAY` (
  ID_ varchar(64),
  REV_ integer,
  NAME_ varchar(255),
  DEPLOYMENT_ID_ varchar(64),
  BYTES_ LONGBLOB,
  GENERATED_ TINYINT,
  primary key (ID_),
  constraint ACT_FK_BYTEARR_DEPL foreign key (DEPLOYMENT_ID_) references ACT_RE_DEPLOYMENT (ID_)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE utf8_bin;

CREATE TABLE `ACT_RE_MODEL` (
  ID_ varchar(64) not null,
  REV_ integer,
  NAME_ varchar(255),
  KEY_ varchar(255),
  CATEGORY_ varchar(255),
  CREATE_TIME_ timestamp(3) null,
  LAST_UPDATE_TIME_ timestamp(3) null,
  VERSION_ integer,
  META_INFO_ varchar(4000),
  DEPLOYMENT_ID_ varchar(64),
  EDITOR_SOURCE_VALUE_ID_ varchar(64),
  EDITOR_SOURCE_EXTRA_VALUE_ID_ varchar(64),
  TENANT_ID_ varchar(255) default '',
  primary key (ID_),
  constraint ACT_FK_MODEL_SOURCE foreign key (EDITOR_SOURCE_VALUE_ID_) references ACT_GE_BYTEARRAY (ID_),
  constraint ACT_FK_MODEL_SOURCE_EXTRA foreign key (EDITOR_SOURCE_EXTRA_VALUE_ID_) references ACT_GE_BYTEARRAY (ID_),
  constraint ACT_FK_MODEL_DEPLOYMENT foreign key (DEPLOYMENT_ID_) references ACT_RE_DEPLOYMENT (ID_)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE utf8_bin;

CREATE TABLE `ACT_RU_EXECUTION` (
  ID_ varchar(64),
  REV_ integer,
  PROC_INST_ID_ varchar(64),
  BUSINESS_KEY_ varchar(255),
  PARENT_ID_ varchar(64),
  PROC_DEF_ID_ varchar(64),
  SUPER_EXEC_ varchar(64),
  ROOT_PROC_INST_ID_ varchar(64),
  ACT_ID_ varchar(255),
  IS_ACTIVE_ TINYINT,
  IS_CONCURRENT_ TINYINT,
  IS_SCOPE_ TINYINT,
  IS_EVENT_SCOPE_ TINYINT,
  IS_MI_ROOT_ TINYINT,
  SUSPENSION_STATE_ integer,
  CACHED_ENT_STATE_ integer,
  TENANT_ID_ varchar(255) default '',
  NAME_ varchar(255),
  START_TIME_ datetime(3),
  START_USER_ID_ varchar(255),
  LOCK_TIME_ timestamp(3) NULL,
  IS_COUNT_ENABLED_ TINYINT,
  EVT_SUBSCR_COUNT_ integer,
  TASK_COUNT_ integer,
  JOB_COUNT_ integer,
  TIMER_JOB_COUNT_ integer,
  SUSP_JOB_COUNT_ integer,
  DEADLETTER_JOB_COUNT_ integer,
  VAR_COUNT_ integer,
  ID_LINK_COUNT_ integer,
  APP_VERSION_ integer,
  primary key (ID_),
  KEY ACT_IDX_EXEC_BUSKEY (BUSINESS_KEY_),
  KEY ACT_IDC_EXEC_ROOT (ROOT_PROC_INST_ID_),
  constraint ACT_FK_EXE_PROCINST foreign key (PROC_INST_ID_) references ACT_RU_EXECUTION (ID_) on delete cascade on update cascade,
  constraint ACT_FK_EXE_PARENT foreign key (PARENT_ID_) references ACT_RU_EXECUTION (ID_) on delete cascade,
  constraint ACT_FK_EXE_SUPER foreign key (SUPER_EXEC_) references ACT_RU_EXECUTION (ID_) on delete cascade,
  constraint ACT_FK_EXE_PROCDEF foreign key (PROC_DEF_ID_) references ACT_RE_PROCDEF (ID_)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE utf8_bin;

CREATE TABLE `ACT_RU_JOB` (
  ID_ varchar(64) NOT NULL,
  REV_ integer,
  TYPE_ varchar(255) NOT NULL,
  LOCK_EXP_TIME_ timestamp(3) NULL,
  LOCK_OWNER_ varchar(255),
  EXCLUSIVE_ boolean,
  EXECUTION_ID_ varchar(64),
  PROCESS_INSTANCE_ID_ varchar(64),
  PROC_DEF_ID_ varchar(64),
  RETRIES_ integer,
  EXCEPTION_STACK_ID_ varchar(64),
  EXCEPTION_MSG_ varchar(4000),
  DUEDATE_ timestamp(3) NULL,
  REPEAT_ varchar(255),
  HANDLER_TYPE_ varchar(255),
  HANDLER_CFG_ varchar(4000),
  TENANT_ID_ varchar(255) default '',
  primary key (ID_),
  constraint ACT_FK_JOB_EXECUTION foreign key (EXECUTION_ID_) references ACT_RU_EXECUTION (ID_),
  constraint ACT_FK_JOB_PROCESS_INSTANCE foreign key (PROCESS_INSTANCE_ID_) references ACT_RU_EXECUTION (ID_),
  constraint ACT_FK_JOB_PROC_DEF foreign key (PROC_DEF_ID_) references ACT_RE_PROCDEF (ID_),
  constraint ACT_FK_JOB_EXCEPTION foreign key (EXCEPTION_STACK_ID_) references ACT_GE_BYTEARRAY (ID_)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE utf8_bin;

CREATE TABLE `ACT_RU_TIMER_JOB` (
  ID_ varchar(64) NOT NULL,
  REV_ integer,
  TYPE_ varchar(255) NOT NULL,
  LOCK_EXP_TIME_ timestamp(3) NULL,
  LOCK_OWNER_ varchar(255),
  EXCLUSIVE_ boolean,
  EXECUTION_ID_ varchar(64),
  PROCESS_INSTANCE_ID_ varchar(64),
  PROC_DEF_ID_ varchar(64),
  RETRIES_ integer,
  EXCEPTION_STACK_ID_ varchar(64),
  EXCEPTION_MSG_ varchar(4000),
  DUEDATE_ timestamp(3) NULL,
  REPEAT_ varchar(255),
  HANDLER_TYPE_ varchar(255),
  HANDLER_CFG_ varchar(4000),
  TENANT_ID_ varchar(255) default '',
  primary key (ID_),
  constraint ACT_FK_TIMER_JOB_EXECUTION foreign key (EXECUTION_ID_) references ACT_RU_EXECUTION (ID_),
  constraint ACT_FK_TIMER_JOB_PROCESS_INSTANCE foreign key (PROCESS_INSTANCE_ID_) references ACT_RU_EXECUTION (ID_),
  constraint ACT_FK_TIMER_JOB_PROC_DEF foreign key (PROC_DEF_ID_) references ACT_RE_PROCDEF (ID_),
  constraint ACT_FK_TIMER_JOB_EXCEPTION foreign key (EXCEPTION_STACK_ID_) references ACT_GE_BYTEARRAY (ID_)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE utf8_bin;

CREATE TABLE `ACT_RU_SUSPENDED_JOB` (
  ID_ varchar(64) NOT NULL,
  REV_ integer,
  TYPE_ varchar(255) NOT NULL,
  EXCLUSIVE_ boolean,
  EXECUTION_ID_ varchar(64),
  PROCESS_INSTANCE_ID_ varchar(64),
  PROC_DEF_ID_ varchar(64),
  RETRIES_ integer,
  EXCEPTION_STACK_ID_ varchar(64),
  EXCEPTION_MSG_ varchar(4000),
  DUEDATE_ timestamp(3) NULL,
  REPEAT_ varchar(255),
  HANDLER_TYPE_ varchar(255),
  HANDLER_CFG_ varchar(4000),
  TENANT_ID_ varchar(255) default '',
  primary key (ID_),
  constraint ACT_FK_SUSPENDED_JOB_EXECUTION foreign key (EXECUTION_ID_) references ACT_RU_EXECUTION (ID_),
  constraint ACT_FK_SUSPENDED_JOB_PROCESS_INSTANCE foreign key (PROCESS_INSTANCE_ID_) references ACT_RU_EXECUTION (ID_),
  constraint ACT_FK_SUSPENDED_JOB_PROC_DEF foreign key (PROC_DEF_ID_) references ACT_RE_PROCDEF (ID_),
  constraint ACT_FK_SUSPENDED_JOB_EXCEPTION foreign key (EXCEPTION_STACK_ID_) references ACT_GE_BYTEARRAY (ID_)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE utf8_bin;

CREATE TABLE `ACT_RU_DEADLETTER_JOB` (
  ID_ varchar(64) NOT NULL,
  REV_ integer,
  TYPE_ varchar(255) NOT NULL,
  EXCLUSIVE_ boolean,
  EXECUTION_ID_ varchar(64),
  PROCESS_INSTANCE_ID_ varchar(64),
  PROC_DEF_ID_ varchar(64),
  EXCEPTION_STACK_ID_ varchar(64),
  EXCEPTION_MSG_ varchar(4000),
  DUEDATE_ timestamp(3) NULL,
  REPEAT_ varchar(255),
  HANDLER_TYPE_ varchar(255),
  HANDLER_CFG_ varchar(4000),
  TENANT_ID_ varchar(255) default '',
  primary key (ID_),
  constraint ACT_FK_DEADLETTER_JOB_EXECUTION foreign key (EXECUTION_ID_) references ACT_RU_EXECUTION (ID_),
  constraint ACT_FK_DEADLETTER_JOB_PROCESS_INSTANCE foreign key (PROCESS_INSTANCE_ID_) references ACT_RU_EXECUTION (ID_),
  constraint ACT_FK_DEADLETTER_JOB_PROC_DEF foreign key (PROC_DEF_ID_) references ACT_RE_PROCDEF (ID_),
  constraint ACT_FK_DEADLETTER_JOB_EXCEPTION foreign key (EXCEPTION_STACK_ID_) references ACT_GE_BYTEARRAY (ID_)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE utf8_bin;

CREATE TABLE `ACT_RU_TASK` (
  ID_ varchar(64),
  REV_ integer,
  EXECUTION_ID_ varchar(64),
  PROC_INST_ID_ varchar(64),
  PROC_DEF_ID_ varchar(64),
  NAME_ varchar(255),
  BUSINESS_KEY_ varchar(255),
  PARENT_TASK_ID_ varchar(64),
  DESCRIPTION_ varchar(4000),
  TASK_DEF_KEY_ varchar(255),
  OWNER_ varchar(255),
  ASSIGNEE_ varchar(255),
  DELEGATION_ varchar(64),
  PRIORITY_ integer,
  CREATE_TIME_ timestamp(3) NULL,
  DUE_DATE_ datetime(3),
  CATEGORY_ varchar(255),
  SUSPENSION_STATE_ integer,
  TENANT_ID_ varchar(255) default '',
  FORM_KEY_ varchar(255),
  CLAIM_TIME_ datetime(3),
  APP_VERSION_ integer,
  primary key (ID_),
  KEY ACT_IDX_TASK_CREATE (CREATE_TIME_),
  constraint ACT_FK_TASK_EXE foreign key (EXECUTION_ID_) references ACT_RU_EXECUTION (ID_),
  constraint ACT_FK_TASK_PROCINST foreign key (PROC_INST_ID_) references ACT_RU_EXECUTION (ID_),
  constraint ACT_FK_TASK_PROCDEF foreign key (PROC_DEF_ID_) references ACT_RE_PROCDEF (ID_),
  CLAIM_TOKEN_ varchar(64),
  KEY ACT_IDX_TASK_CLAIM_TOKEN (CLAIM_TOKEN_)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE utf8_bin;

CREATE TABLE `ACT_RU_IDENTITYLINK` (
  ID_ varchar(64),
  REV_ integer,
  GROUP_ID_ varchar(255),
  TYPE_ varchar(255),
  USER_ID_ varchar(255),
  TASK_ID_ varchar(64),
  PROC_INST_ID_ varchar(64),
  PROC_DEF_ID_ varchar(64),
  primary key (ID_),
  KEY ACT_IDX_IDENT_LNK_USER (USER_ID_),
  KEY ACT_IDX_IDENT_LNK_GROUP (GROUP_ID_),
  KEY ACT_IDX_ATHRZ_PROCEDEF (PROC_DEF_ID_),
  constraint ACT_FK_TSKASS_TASK foreign key (TASK_ID_) references ACT_RU_TASK (ID_),
  constraint ACT_FK_ATHRZ_PROCEDEF foreign key (PROC_DEF_ID_) references ACT_RE_PROCDEF(ID_),
  constraint ACT_FK_IDL_PROCINST foreign key (PROC_INST_ID_) references ACT_RU_EXECUTION (ID_),
  DETAILS_ LONGBLOB,
  KEY ACT_IDX_IDENT_LNK_TASK (TASK_ID_ ASC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE utf8_bin;

CREATE TABLE `ACT_RU_VARIABLE` (
  ID_ varchar(64) not null,
  REV_ integer,
  TYPE_ varchar(255) not null,
  NAME_ varchar(255) not null,
  EXECUTION_ID_ varchar(64),
  PROC_INST_ID_ varchar(64),
  TASK_ID_ varchar(64),
  BYTEARRAY_ID_ varchar(64),
  DOUBLE_ double,
  LONG_ bigint,
  TEXT_ varchar(4000),
  TEXT2_ varchar(4000),
  primary key (ID_),
  KEY ACT_IDX_VARIABLE_TASK_ID (TASK_ID_),
  constraint ACT_FK_VAR_EXE foreign key (EXECUTION_ID_) references ACT_RU_EXECUTION (ID_),
  constraint ACT_FK_VAR_PROCINST foreign key (PROC_INST_ID_) references ACT_RU_EXECUTION(ID_),
  constraint ACT_FK_VAR_BYTEARRAY foreign key (BYTEARRAY_ID_) references ACT_GE_BYTEARRAY (ID_)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE utf8_bin;

CREATE TABLE `ACT_RU_EVENT_SUBSCR` (
  ID_ varchar(64) not null,
  REV_ integer,
  EVENT_TYPE_ varchar(255) not null,
  EVENT_NAME_ varchar(255),
  EXECUTION_ID_ varchar(64),
  PROC_INST_ID_ varchar(64),
  ACTIVITY_ID_ varchar(64),
  CONFIGURATION_ varchar(255),
  CREATED_ timestamp(3) not null DEFAULT CURRENT_TIMESTAMP(3),
  PROC_DEF_ID_ varchar(64),
  TENANT_ID_ varchar(255) default '',
  primary key (ID_),
  KEY ACT_IDX_EVENT_SUBSCR_CONFIG_ (CONFIGURATION_),
  constraint ACT_FK_EVENT_EXEC foreign key (EXECUTION_ID_) references ACT_RU_EXECUTION(ID_)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE utf8_bin;

CREATE TABLE `ACT_PROCDEF_INFO` (
  ID_ varchar(64) not null,
  PROC_DEF_ID_ varchar(64) not null,
  REV_ integer,
  INFO_JSON_ID_ varchar(64),
  primary key (ID_),
  KEY ACT_IDX_INFO_PROCDEF (PROC_DEF_ID_),
  constraint ACT_FK_INFO_JSON_BA foreign key (INFO_JSON_ID_) references ACT_GE_BYTEARRAY (ID_),
  constraint ACT_FK_INFO_PROCDEF foreign key (PROC_DEF_ID_) references ACT_RE_PROCDEF (ID_),
  constraint ACT_UNIQ_INFO_PROCDEF unique (PROC_DEF_ID_)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE utf8_bin;

CREATE TABLE `ACT_RU_INTEGRATION` (
  ID_ varchar(64) not null,
  EXECUTION_ID_ varchar(64),
  PROCESS_INSTANCE_ID_ varchar(64),
  PROC_DEF_ID_ varchar(64),
  FLOW_NODE_ID_ varchar(64),
  CREATED_DATE_ timestamp(3),
  primary key (ID_),
  constraint ACT_FK_INT_EXECUTION foreign key (EXECUTION_ID_) references ACT_RU_EXECUTION (ID_) on delete cascade,
  constraint ACT_FK_INT_PROC_INST foreign key (PROCESS_INSTANCE_ID_) references ACT_RU_EXECUTION (ID_),
  constraint ACT_FK_INT_PROC_DEF foreign key (PROC_DEF_ID_) references ACT_RE_PROCDEF (ID_)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE utf8_bin;

-- Required generic seed data. Administrator and process deployment are application initialization.

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1', '系统管理', '0', '1', 'system',           null, '', 1, 0, 'M', '0', '0', '', 'system',   'admin', sysdate(), '', null, '系统管理目录');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('2', '系统监控', '0', '2', 'monitor',          null, '', 1, 0, 'M', '0', '0', '', 'monitor',  'admin', sysdate(), '', null, '系统监控目录');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('100',  '用户管理', '1',   '1', 'user',       'system/user/index',        '', 1, 0, 'C', '0', '0', 'system:user:list',        'user',          'admin', sysdate(), '', null, '用户管理菜单');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('101',  '角色管理', '1',   '2', 'role',       'system/role/index',        '', 1, 0, 'C', '0', '0', 'system:role:list',        'peoples',       'admin', sysdate(), '', null, '角色管理菜单');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('102',  '菜单管理', '1',   '3', 'menu',       'system/menu/index',        '', 1, 0, 'C', '0', '0', 'system:menu:list',        'tree-table',    'admin', sysdate(), '', null, '菜单管理菜单');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('103',  '部门管理', '1',   '4', 'dept',       'system/dept/index',        '', 1, 0, 'C', '0', '0', 'system:dept:list',        'tree',          'admin', sysdate(), '', null, '部门管理菜单');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('104',  '岗位管理', '1',   '5', 'post',       'system/post/index',        '', 1, 0, 'C', '0', '0', 'system:post:list',        'post',          'admin', sysdate(), '', null, '岗位管理菜单');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('105',  '字典管理', '1',   '6', 'dict',       'system/dict/index',        '', 1, 0, 'C', '0', '0', 'system:dict:list',        'dict',          'admin', sysdate(), '', null, '字典管理菜单');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('106',  '参数设置', '1',   '7', 'config',     'system/config/index',      '', 1, 0, 'C', '0', '0', 'system:config:list',      'edit',          'admin', sysdate(), '', null, '参数设置菜单');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('107',  '通知公告', '1',   '8', 'notice',     'system/notice/index',      '', 1, 0, 'C', '0', '0', 'system:notice:list',      'message',       'admin', sysdate(), '', null, '通知公告菜单');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('108',  '日志管理', '1',   '9', 'log',        '',                         '', 1, 0, 'M', '0', '0', '',                        'log',           'admin', sysdate(), '', null, '日志管理菜单');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('109',  '在线用户', '2',   '1', 'online',     'monitor/online/index',     '', 1, 0, 'C', '0', '0', 'monitor:online:list',     'online',        'admin', sysdate(), '', null, '在线用户菜单');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('110',  '定时任务', '2',   '2', 'job',        'monitor/job/index',        '', 1, 0, 'C', '0', '0', 'monitor:job:list',        'job',           'admin', sysdate(), '', null, '定时任务菜单');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('111',  '数据监控', '2',   '3', 'druid',      'monitor/druid/index',      '', 1, 0, 'C', '0', '0', 'monitor:druid:list',      'druid',         'admin', sysdate(), '', null, '数据监控菜单');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('112',  '服务监控', '2',   '4', 'server',     'monitor/server/index',     '', 1, 0, 'C', '0', '0', 'monitor:server:list',     'server',        'admin', sysdate(), '', null, '服务监控菜单');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('113',  '缓存监控', '2',   '5', 'cache',      'monitor/cache/index',      '', 1, 0, 'C', '0', '0', 'monitor:cache:list',      'redis',         'admin', sysdate(), '', null, '缓存监控菜单');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('114',  '缓存列表', '2',   '6', 'cacheList',  'monitor/cache/list',       '', 1, 0, 'C', '0', '0', 'monitor:cache:list',      'redis-list',    'admin', sysdate(), '', null, '缓存列表菜单');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('500',  '操作日志', '108', '1', 'operlog',    'monitor/operlog/index',    '', 1, 0, 'C', '0', '0', 'monitor:operlog:list',    'form',          'admin', sysdate(), '', null, '操作日志菜单');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('501',  '登录日志', '108', '2', 'logininfor', 'monitor/logininfor/index', '', 1, 0, 'C', '0', '0', 'monitor:logininfor:list', 'logininfor',    'admin', sysdate(), '', null, '登录日志菜单');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1000', '用户查询', '100', '1',  '', '', '', 1, 0, 'F', '0', '0', 'system:user:query',          '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1001', '用户新增', '100', '2',  '', '', '', 1, 0, 'F', '0', '0', 'system:user:add',            '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1002', '用户修改', '100', '3',  '', '', '', 1, 0, 'F', '0', '0', 'system:user:edit',           '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1003', '用户删除', '100', '4',  '', '', '', 1, 0, 'F', '0', '0', 'system:user:remove',         '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1004', '用户导出', '100', '5',  '', '', '', 1, 0, 'F', '0', '0', 'system:user:export',         '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1005', '用户导入', '100', '6',  '', '', '', 1, 0, 'F', '0', '0', 'system:user:import',         '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1006', '重置密码', '100', '7',  '', '', '', 1, 0, 'F', '0', '0', 'system:user:resetPwd',       '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1007', '角色查询', '101', '1',  '', '', '', 1, 0, 'F', '0', '0', 'system:role:query',          '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1008', '角色新增', '101', '2',  '', '', '', 1, 0, 'F', '0', '0', 'system:role:add',            '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1009', '角色修改', '101', '3',  '', '', '', 1, 0, 'F', '0', '0', 'system:role:edit',           '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1010', '角色删除', '101', '4',  '', '', '', 1, 0, 'F', '0', '0', 'system:role:remove',         '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1011', '角色导出', '101', '5',  '', '', '', 1, 0, 'F', '0', '0', 'system:role:export',         '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1012', '菜单查询', '102', '1',  '', '', '', 1, 0, 'F', '0', '0', 'system:menu:query',          '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1013', '菜单新增', '102', '2',  '', '', '', 1, 0, 'F', '0', '0', 'system:menu:add',            '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1014', '菜单修改', '102', '3',  '', '', '', 1, 0, 'F', '0', '0', 'system:menu:edit',           '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1015', '菜单删除', '102', '4',  '', '', '', 1, 0, 'F', '0', '0', 'system:menu:remove',         '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1016', '部门查询', '103', '1',  '', '', '', 1, 0, 'F', '0', '0', 'system:dept:query',          '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1017', '部门新增', '103', '2',  '', '', '', 1, 0, 'F', '0', '0', 'system:dept:add',            '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1018', '部门修改', '103', '3',  '', '', '', 1, 0, 'F', '0', '0', 'system:dept:edit',           '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1019', '部门删除', '103', '4',  '', '', '', 1, 0, 'F', '0', '0', 'system:dept:remove',         '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1020', '岗位查询', '104', '1',  '', '', '', 1, 0, 'F', '0', '0', 'system:post:query',          '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1021', '岗位新增', '104', '2',  '', '', '', 1, 0, 'F', '0', '0', 'system:post:add',            '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1022', '岗位修改', '104', '3',  '', '', '', 1, 0, 'F', '0', '0', 'system:post:edit',           '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1023', '岗位删除', '104', '4',  '', '', '', 1, 0, 'F', '0', '0', 'system:post:remove',         '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1024', '岗位导出', '104', '5',  '', '', '', 1, 0, 'F', '0', '0', 'system:post:export',         '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1025', '字典查询', '105', '1', '#', '', '', 1, 0, 'F', '0', '0', 'system:dict:query',          '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1026', '字典新增', '105', '2', '#', '', '', 1, 0, 'F', '0', '0', 'system:dict:add',            '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1027', '字典修改', '105', '3', '#', '', '', 1, 0, 'F', '0', '0', 'system:dict:edit',           '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1028', '字典删除', '105', '4', '#', '', '', 1, 0, 'F', '0', '0', 'system:dict:remove',         '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1029', '字典导出', '105', '5', '#', '', '', 1, 0, 'F', '0', '0', 'system:dict:export',         '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1030', '参数查询', '106', '1', '#', '', '', 1, 0, 'F', '0', '0', 'system:config:query',        '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1031', '参数新增', '106', '2', '#', '', '', 1, 0, 'F', '0', '0', 'system:config:add',          '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1032', '参数修改', '106', '3', '#', '', '', 1, 0, 'F', '0', '0', 'system:config:edit',         '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1033', '参数删除', '106', '4', '#', '', '', 1, 0, 'F', '0', '0', 'system:config:remove',       '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1034', '参数导出', '106', '5', '#', '', '', 1, 0, 'F', '0', '0', 'system:config:export',       '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1035', '公告查询', '107', '1', '#', '', '', 1, 0, 'F', '0', '0', 'system:notice:query',        '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1036', '公告新增', '107', '2', '#', '', '', 1, 0, 'F', '0', '0', 'system:notice:add',          '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1037', '公告修改', '107', '3', '#', '', '', 1, 0, 'F', '0', '0', 'system:notice:edit',         '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1038', '公告删除', '107', '4', '#', '', '', 1, 0, 'F', '0', '0', 'system:notice:remove',       '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1039', '操作查询', '500', '1', '#', '', '', 1, 0, 'F', '0', '0', 'monitor:operlog:query',      '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1040', '操作删除', '500', '2', '#', '', '', 1, 0, 'F', '0', '0', 'monitor:operlog:remove',     '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1041', '日志导出', '500', '3', '#', '', '', 1, 0, 'F', '0', '0', 'monitor:operlog:export',     '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1042', '登录查询', '501', '1', '#', '', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:query',   '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1043', '登录删除', '501', '2', '#', '', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:remove',  '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1044', '日志导出', '501', '3', '#', '', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:export',  '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1045', '账户解锁', '501', '4', '#', '', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:unlock',  '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1046', '在线查询', '109', '1', '#', '', '', 1, 0, 'F', '0', '0', 'monitor:online:query',       '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1047', '批量强退', '109', '2', '#', '', '', 1, 0, 'F', '0', '0', 'monitor:online:batchLogout', '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1048', '单条强退', '109', '3', '#', '', '', 1, 0, 'F', '0', '0', 'monitor:online:forceLogout', '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1049', '任务查询', '110', '1', '#', '', '', 1, 0, 'F', '0', '0', 'monitor:job:query',          '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1050', '任务新增', '110', '2', '#', '', '', 1, 0, 'F', '0', '0', 'monitor:job:add',            '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1051', '任务修改', '110', '3', '#', '', '', 1, 0, 'F', '0', '0', 'monitor:job:edit',           '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1052', '任务删除', '110', '4', '#', '', '', 1, 0, 'F', '0', '0', 'monitor:job:remove',         '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1053', '状态修改', '110', '5', '#', '', '', 1, 0, 'F', '0', '0', 'monitor:job:changeStatus',   '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,update_by,update_time,remark) VALUES('1054', '任务导出', '110', '6', '#', '', '', 1, 0, 'F', '0', '0', 'monitor:job:export',         '#', 'admin', sysdate(), '', null, '');

INSERT INTO sys_dict_type (dict_id,dict_name,dict_type,status,create_by,create_time,update_by,update_time,remark) VALUES(1,  '用户性别', 'sys_user_sex',        '0', 'admin', sysdate(), '', null, '用户性别列表');

INSERT INTO sys_dict_type (dict_id,dict_name,dict_type,status,create_by,create_time,update_by,update_time,remark) VALUES(2,  '菜单状态', 'sys_show_hide',       '0', 'admin', sysdate(), '', null, '菜单状态列表');

INSERT INTO sys_dict_type (dict_id,dict_name,dict_type,status,create_by,create_time,update_by,update_time,remark) VALUES(3,  '系统开关', 'sys_normal_disable',  '0', 'admin', sysdate(), '', null, '系统开关列表');

INSERT INTO sys_dict_type (dict_id,dict_name,dict_type,status,create_by,create_time,update_by,update_time,remark) VALUES(4,  '任务状态', 'sys_job_status',      '0', 'admin', sysdate(), '', null, '任务状态列表');

INSERT INTO sys_dict_type (dict_id,dict_name,dict_type,status,create_by,create_time,update_by,update_time,remark) VALUES(5,  '任务分组', 'sys_job_group',       '0', 'admin', sysdate(), '', null, '任务分组列表');

INSERT INTO sys_dict_type (dict_id,dict_name,dict_type,status,create_by,create_time,update_by,update_time,remark) VALUES(6,  '系统是否', 'sys_yes_no',          '0', 'admin', sysdate(), '', null, '系统是否列表');

INSERT INTO sys_dict_type (dict_id,dict_name,dict_type,status,create_by,create_time,update_by,update_time,remark) VALUES(7,  '通知类型', 'sys_notice_type',     '0', 'admin', sysdate(), '', null, '通知类型列表');

INSERT INTO sys_dict_type (dict_id,dict_name,dict_type,status,create_by,create_time,update_by,update_time,remark) VALUES(8,  '通知状态', 'sys_notice_status',   '0', 'admin', sysdate(), '', null, '通知状态列表');

INSERT INTO sys_dict_type (dict_id,dict_name,dict_type,status,create_by,create_time,update_by,update_time,remark) VALUES(9,  '操作类型', 'sys_oper_type',       '0', 'admin', sysdate(), '', null, '操作类型列表');

INSERT INTO sys_dict_type (dict_id,dict_name,dict_type,status,create_by,create_time,update_by,update_time,remark) VALUES(10, '系统状态', 'sys_common_status',   '0', 'admin', sysdate(), '', null, '登录状态列表');

INSERT INTO sys_dict_data (dict_code,dict_sort,dict_label,dict_value,dict_type,css_class,list_class,is_default,status,create_by,create_time,update_by,update_time,remark) VALUES(1,  1,  '男',       '0',       'sys_user_sex',        '',   '',        'Y', '0', 'admin', sysdate(), '', null, '性别男');

INSERT INTO sys_dict_data (dict_code,dict_sort,dict_label,dict_value,dict_type,css_class,list_class,is_default,status,create_by,create_time,update_by,update_time,remark) VALUES(2,  2,  '女',       '1',       'sys_user_sex',        '',   '',        'N', '0', 'admin', sysdate(), '', null, '性别女');

INSERT INTO sys_dict_data (dict_code,dict_sort,dict_label,dict_value,dict_type,css_class,list_class,is_default,status,create_by,create_time,update_by,update_time,remark) VALUES(3,  3,  '未知',     '2',       'sys_user_sex',        '',   '',        'N', '0', 'admin', sysdate(), '', null, '性别未知');

INSERT INTO sys_dict_data (dict_code,dict_sort,dict_label,dict_value,dict_type,css_class,list_class,is_default,status,create_by,create_time,update_by,update_time,remark) VALUES(4,  1,  '显示',     '0',       'sys_show_hide',       '',   'primary', 'Y', '0', 'admin', sysdate(), '', null, '显示菜单');

INSERT INTO sys_dict_data (dict_code,dict_sort,dict_label,dict_value,dict_type,css_class,list_class,is_default,status,create_by,create_time,update_by,update_time,remark) VALUES(5,  2,  '隐藏',     '1',       'sys_show_hide',       '',   'danger',  'N', '0', 'admin', sysdate(), '', null, '隐藏菜单');

INSERT INTO sys_dict_data (dict_code,dict_sort,dict_label,dict_value,dict_type,css_class,list_class,is_default,status,create_by,create_time,update_by,update_time,remark) VALUES(6,  1,  '正常',     '0',       'sys_normal_disable',  '',   'primary', 'Y', '0', 'admin', sysdate(), '', null, '正常状态');

INSERT INTO sys_dict_data (dict_code,dict_sort,dict_label,dict_value,dict_type,css_class,list_class,is_default,status,create_by,create_time,update_by,update_time,remark) VALUES(7,  2,  '停用',     '1',       'sys_normal_disable',  '',   'danger',  'N', '0', 'admin', sysdate(), '', null, '停用状态');

INSERT INTO sys_dict_data (dict_code,dict_sort,dict_label,dict_value,dict_type,css_class,list_class,is_default,status,create_by,create_time,update_by,update_time,remark) VALUES(8,  1,  '正常',     '0',       'sys_job_status',      '',   'primary', 'Y', '0', 'admin', sysdate(), '', null, '正常状态');

INSERT INTO sys_dict_data (dict_code,dict_sort,dict_label,dict_value,dict_type,css_class,list_class,is_default,status,create_by,create_time,update_by,update_time,remark) VALUES(9,  2,  '暂停',     '1',       'sys_job_status',      '',   'danger',  'N', '0', 'admin', sysdate(), '', null, '停用状态');

INSERT INTO sys_dict_data (dict_code,dict_sort,dict_label,dict_value,dict_type,css_class,list_class,is_default,status,create_by,create_time,update_by,update_time,remark) VALUES(10, 1,  '默认',     'DEFAULT', 'sys_job_group',       '',   '',        'Y', '0', 'admin', sysdate(), '', null, '默认分组');

INSERT INTO sys_dict_data (dict_code,dict_sort,dict_label,dict_value,dict_type,css_class,list_class,is_default,status,create_by,create_time,update_by,update_time,remark) VALUES(11, 2,  '系统',     'SYSTEM',  'sys_job_group',       '',   '',        'N', '0', 'admin', sysdate(), '', null, '系统分组');

INSERT INTO sys_dict_data (dict_code,dict_sort,dict_label,dict_value,dict_type,css_class,list_class,is_default,status,create_by,create_time,update_by,update_time,remark) VALUES(12, 1,  '是',       'Y',       'sys_yes_no',          '',   'primary', 'Y', '0', 'admin', sysdate(), '', null, '系统默认是');

INSERT INTO sys_dict_data (dict_code,dict_sort,dict_label,dict_value,dict_type,css_class,list_class,is_default,status,create_by,create_time,update_by,update_time,remark) VALUES(13, 2,  '否',       'N',       'sys_yes_no',          '',   'danger',  'N', '0', 'admin', sysdate(), '', null, '系统默认否');

INSERT INTO sys_dict_data (dict_code,dict_sort,dict_label,dict_value,dict_type,css_class,list_class,is_default,status,create_by,create_time,update_by,update_time,remark) VALUES(14, 1,  '通知',     '1',       'sys_notice_type',     '',   'warning', 'Y', '0', 'admin', sysdate(), '', null, '通知');

INSERT INTO sys_dict_data (dict_code,dict_sort,dict_label,dict_value,dict_type,css_class,list_class,is_default,status,create_by,create_time,update_by,update_time,remark) VALUES(15, 2,  '公告',     '2',       'sys_notice_type',     '',   'success', 'N', '0', 'admin', sysdate(), '', null, '公告');

INSERT INTO sys_dict_data (dict_code,dict_sort,dict_label,dict_value,dict_type,css_class,list_class,is_default,status,create_by,create_time,update_by,update_time,remark) VALUES(16, 1,  '正常',     '0',       'sys_notice_status',   '',   'primary', 'Y', '0', 'admin', sysdate(), '', null, '正常状态');

INSERT INTO sys_dict_data (dict_code,dict_sort,dict_label,dict_value,dict_type,css_class,list_class,is_default,status,create_by,create_time,update_by,update_time,remark) VALUES(17, 2,  '关闭',     '1',       'sys_notice_status',   '',   'danger',  'N', '0', 'admin', sysdate(), '', null, '关闭状态');

INSERT INTO sys_dict_data (dict_code,dict_sort,dict_label,dict_value,dict_type,css_class,list_class,is_default,status,create_by,create_time,update_by,update_time,remark) VALUES(18, 99, '其他',     '0',       'sys_oper_type',       '',   'info',    'N', '0', 'admin', sysdate(), '', null, '其他操作');

INSERT INTO sys_dict_data (dict_code,dict_sort,dict_label,dict_value,dict_type,css_class,list_class,is_default,status,create_by,create_time,update_by,update_time,remark) VALUES(19, 1,  '新增',     '1',       'sys_oper_type',       '',   'info',    'N', '0', 'admin', sysdate(), '', null, '新增操作');

INSERT INTO sys_dict_data (dict_code,dict_sort,dict_label,dict_value,dict_type,css_class,list_class,is_default,status,create_by,create_time,update_by,update_time,remark) VALUES(20, 2,  '修改',     '2',       'sys_oper_type',       '',   'info',    'N', '0', 'admin', sysdate(), '', null, '修改操作');

INSERT INTO sys_dict_data (dict_code,dict_sort,dict_label,dict_value,dict_type,css_class,list_class,is_default,status,create_by,create_time,update_by,update_time,remark) VALUES(21, 3,  '删除',     '3',       'sys_oper_type',       '',   'danger',  'N', '0', 'admin', sysdate(), '', null, '删除操作');

INSERT INTO sys_dict_data (dict_code,dict_sort,dict_label,dict_value,dict_type,css_class,list_class,is_default,status,create_by,create_time,update_by,update_time,remark) VALUES(22, 4,  '授权',     '4',       'sys_oper_type',       '',   'primary', 'N', '0', 'admin', sysdate(), '', null, '授权操作');

INSERT INTO sys_dict_data (dict_code,dict_sort,dict_label,dict_value,dict_type,css_class,list_class,is_default,status,create_by,create_time,update_by,update_time,remark) VALUES(23, 5,  '导出',     '5',       'sys_oper_type',       '',   'warning', 'N', '0', 'admin', sysdate(), '', null, '导出操作');

INSERT INTO sys_dict_data (dict_code,dict_sort,dict_label,dict_value,dict_type,css_class,list_class,is_default,status,create_by,create_time,update_by,update_time,remark) VALUES(24, 6,  '导入',     '6',       'sys_oper_type',       '',   'warning', 'N', '0', 'admin', sysdate(), '', null, '导入操作');

INSERT INTO sys_dict_data (dict_code,dict_sort,dict_label,dict_value,dict_type,css_class,list_class,is_default,status,create_by,create_time,update_by,update_time,remark) VALUES(25, 7,  '强退',     '7',       'sys_oper_type',       '',   'danger',  'N', '0', 'admin', sysdate(), '', null, '强退操作');

INSERT INTO sys_dict_data (dict_code,dict_sort,dict_label,dict_value,dict_type,css_class,list_class,is_default,status,create_by,create_time,update_by,update_time,remark) VALUES(27, 9,  '清空数据', '9',       'sys_oper_type',       '',   'danger',  'N', '0', 'admin', sysdate(), '', null, '清空操作');

INSERT INTO sys_dict_data (dict_code,dict_sort,dict_label,dict_value,dict_type,css_class,list_class,is_default,status,create_by,create_time,update_by,update_time,remark) VALUES(28, 1,  '成功',     '0',       'sys_common_status',   '',   'primary', 'N', '0', 'admin', sysdate(), '', null, '正常状态');

INSERT INTO sys_dict_data (dict_code,dict_sort,dict_label,dict_value,dict_type,css_class,list_class,is_default,status,create_by,create_time,update_by,update_time,remark) VALUES(29, 2,  '失败',     '1',       'sys_common_status',   '',   'danger',  'N', '0', 'admin', sysdate(), '', null, '停用状态');

INSERT INTO sys_dept (dept_id,parent_id,ancestors,dept_name,order_num,status,del_flag,create_by,create_time) VALUES (100,0,'0','Twinkle',0,'0','0','bootstrap',NOW()),(101,100,'0,100','研发部',1,'0','0','bootstrap',NOW()),(102,100,'0,100','运营部',2,'0','0','bootstrap',NOW());

INSERT INTO sys_role (role_id,role_name,role_key,role_sort,status,del_flag,create_by,create_time) VALUES (1,'Twinkle 管理员','admin',1,'0','0','bootstrap',NOW());

INSERT INTO sys_post (post_id,post_code,post_name,post_sort,status,create_by,create_time) VALUES (1,'administrator','系统管理员',1,'0','bootstrap',NOW());

INSERT INTO sys_config (config_name,config_key,config_value,config_type,create_by,create_time) VALUES ('Twinkle 品牌名称','twinkle.brand','Twinkle','Y','bootstrap',NOW()),('登录验证码','sys.account.captchaEnabled','false','Y','bootstrap',NOW()),('允许自助注册','sys.account.registerUser','false','Y','bootstrap',NOW()),('登录黑名单','sys.login.blackIPList','','Y','bootstrap',NOW()),('密码过期天数','sys.account.passwordValidateDays','0','Y','bootstrap',NOW()),('初始密码提醒','sys.account.initPasswordModify','0','Y','bootstrap',NOW());

INSERT INTO sys_dict_type (dict_name,dict_type,status,create_by,create_time) VALUES ('工作流角色','workflow_role','0','bootstrap',NOW()),('申请状态','twinkle_application_status','0','bootstrap',NOW());

INSERT INTO sys_dict_data (dict_label,dict_value,dict_type,status,dict_sort,create_by,create_time) VALUES ('草稿','draft','twinkle_application_status','0',1,'bootstrap',NOW()),('审批中','in_review','twinkle_application_status','0',2,'bootstrap',NOW()),('已通过','approved','twinkle_application_status','0',3,'bootstrap',NOW()),('已驳回','returned','twinkle_application_status','0',4,'bootstrap',NOW()),('已作废','invalid','twinkle_application_status','0',5,'bootstrap',NOW());

INSERT INTO sys_menu
(menu_id,menu_name,parent_id,order_num,path,component,menu_type,visible,status,perms,is_frame,is_cache,icon,create_by,create_time)
VALUES
(3000,'通用申请',0,3,'applications','demo/applications/index','C','0','0','',1,0,'workflow','bootstrap',NOW()),
(3001,'流程定义',0,4,'definitions','workflow/definitions/index','C','0','0','activiti:definition:manage',1,0,'workflow','bootstrap',NOW()),
(3002,'文件存储',0,5,'files','common/files/index','C','0','0','',1,0,'attachment','bootstrap',NOW()),
(3003,'引擎底层维护',3001,1,'','','F','1','0','activiti:engine:manage',1,0,'#','bootstrap',NOW());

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

INSERT INTO ACT_GE_PROPERTY (NAME_, VALUE_, REV_) VALUES ('schema.version', '9.1.1', 1), ('schema.history', 'create(9.1.1)', 1), ('next.dbid', '1', 1);

INSERT INTO sys_dict_data (dict_sort,dict_label,dict_value,dict_type,status,create_by,create_time) VALUES (1001,'supplier_review_role','','workflow_role','0','bootstrap',NOW()), (1002,'supplier_approve_role','','workflow_role','0','bootstrap',NOW());

-- Personal memo structure and explicit menu permissions.

CREATE TABLE `biz_memo` (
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
