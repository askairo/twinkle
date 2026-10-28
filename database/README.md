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
| V6__isolated_activiti_9_1_upgrade.sql | 固定官方升级步骤：列/索引、运行JSON类名及schema元数据升级到9.1.1 |
| V7__isolated_activiti_historic_json_metadata.sql | 项目补充：只转换历史json/longJson的Jackson类名，不改正文或Blob |
| V8__application_multi_approver_inputs.sql | 申请的单人/会审/或审模式及规范账号列表，旧数据默认单人 |
| V9__workflow_multi_approver_summary_capacity.sql | 既有流程当前审批人摘要扩容，容纳30人；不重复建投票表 |
| V10__supplier_onboarding_foundation.sql | 供应商主表/联系人两张业务表、编号规则、状态字典和菜单 |
| V11__supplier_workflow_roles.sql | 两个workflow_role业务审批角色占位，账号值由管理员显式配置 |
| V12__supplier_creation_idempotency.sql | 供应商创建请求幂等字段/索引，防重复创建 |

V1—V9的基础表41 + 引擎表25 + Flyway历史表1 = 67；V10新增两张业务表，当前V1—V12初始化合计69张表。组织根节点为 Twinkle，下设通用研发/运营示例部门，不包含原公司组织和人员。仅首次启动通过 Java 创建管理员及角色/岗位关系，SQL 不固化密码或密码散列。供应商审批账号不会自动生成；见[供应商配置](../docs/supplier-onboarding.md)和[从零启动](../docs/new-machine.md)。

## 非破坏性行为

- 仅对配置的数据库执行 CREATE DATABASE IF NOT EXISTS；标识符经过校验。
- 非空且没有 Flyway 历史的库拒绝接管，不自动 baseline、不清库。
- `clean-disabled=true`，生产和开发均不提供默认 reset/drop。
- Activiti 自动改表关闭；引擎版本升级必须同步审查官方 DDL。
- 已应用的迁移不可修改、重命名或重新格式化。V6/V7保留原实验时文件名，以免已有验证历史失配；修复只能新增迁移。
- V2/V3仍为8.0官方初始DDL，随后由V6升级；文件名含8不表示最终引擎仍是8。最终schema9.1.1与artifact9.1.0-alpha.98不同。
- 项目JDK/实际MySQL9.7检查在CLI写入之前完成；不通过改Flyway历史或schema.version绕过兼容性。

## 种子与管理员

包含管理员角色、系统岗位、系统菜单/操作权限、基础字典、注册/验证码开关、Twinkle 品牌及申请状态字典。空字典返回空集合，不依赖虚构审批账号。

管理员 ID=1 与平台超级管理员判断保持一致。账号、随机初始密码来自本机 `TWINKLE_ADMIN_*`，BCrypt 后写入数据库；存在时不重置。初始化输出不会打印密码。

验证码开发种子默认关闭，注册默认关闭。生产部署需按安全策略开启验证码、配置访问控制与独立最小权限数据库账号，不应使用本机管理员连接作为生产应用账号。

## 版本与验收边界

当前是固定Activiti9.1.0-alpha.98开发基线，不用于生产发布。数据库目标MySQL9.7 LTS（已实测9.7.4），驱动9.7.0；不再把旧MySQL5.7启动成功当成兼容证明，实际历史查询需要窗口函数。

已用自建旧8完成/在途/退回实例在9.7上演练真实V1—V5→V6/V7，验证密码/配置/定义/旧会话/变量/历史/续批与完整重启。JSON必须通过原生HistoryService验证ObjectNode/ArrayNode/longJson和VariableUpdate，不以普通审批成功代替。

该演练源/目标数据库均9.7，未认证真正5.7→9.7数据库搬迁。原3306/真实数据切换、备份/导入/回滚、其他数据库版本、Docker及生产必须单独授权和验收。派生项目使用新schema，不混用原项目数据/迁移历史。

Activiti 官方脚本版权与许可见 THIRD-PARTY-NOTICES.md。测试不得读取或修改其他业务数据库。
