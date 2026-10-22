# Twinkle 数据库初始化

## 唯一迁移入口

正式脚本位于 `twinkle-admin/src/main/resources/db/migration`，由 Flyway 按版本管理。不要手工创建 Flyway 历史行，不导入旧业务补丁，不重复手工执行 CREATE TABLE 脚本。

| 文件 | 内容 |
|---|---|
| V1__twinkle_foundation.sql | 41 张基础表：人员、公司/部门树、岗位、角色关系、菜单、字典、配置、日志、任务、代码规则、生成器、文件与通用审批/申请等；只包含通用种子 |
| V2__activiti_8_engine.sql | Activiti 8 官方 MySQL 引擎 DDL，17 张表 |
| V3__activiti_8_history.sql | Activiti 8 官方 MySQL 历史 DDL，8 张表 |
| V4__foundation_alignment.sql | 旧实体兼容列补齐，保留已有数据 |
| V5__twinkle_workspace_menus.sql | 通用申请、流程定义、文件及显式引擎管理权限 |

应用基础表 41 + 引擎表 25 + Flyway 历史表 1 = 67。组织根节点为 Twinkle，下设通用研发/运营示例部门，不包含原公司组织和人员。仅首次启动通过 Java 创建管理员及角色/岗位关系，SQL 不固化密码或密码散列。

## 非破坏性行为

- 仅对配置的数据库执行 CREATE DATABASE IF NOT EXISTS；标识符经过校验。
- 非空且没有 Flyway 历史的库拒绝接管，不自动 baseline、不清库。
- `clean-disabled=true`，生产和开发均不提供默认 reset/drop。
- Activiti 自动改表关闭；引擎版本升级必须同步审查官方 DDL。
- 已应用的迁移不可修改。修复通过新增迁移交付，不能因为空库验证方便而重置已有实例。

## 种子与管理员

包含管理员角色、系统岗位、系统菜单/操作权限、基础字典、注册/验证码开关、Twinkle 品牌及申请状态字典。空字典返回空集合，不依赖虚构审批账号。

管理员 ID=1 与平台超级管理员判断保持一致。账号、随机初始密码来自本机 `TWINKLE_ADMIN_*`，BCrypt 后写入数据库；存在时不重置。初始化输出不会打印密码。

验证码开发种子默认关闭，注册默认关闭。生产部署需按安全策略开启验证码、配置访问控制与独立最小权限数据库账号，不应使用本机管理员连接作为生产应用账号。

## 版本与验收边界

实际验证：本地 MySQL 5.7.31、从空库应用全部迁移、重复运行、完整接口与浏览器联调。语法兼容 5.7/8.4，但当前机器未运行 8.4；新部署推荐 8.4 LTS。

Activiti 官方脚本版权与许可见 THIRD-PARTY-NOTICES.md。测试不得读取或修改其他业务数据库。
