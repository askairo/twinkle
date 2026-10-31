# ✦ Twinkle

**Build something bright.**

Java 25 / Spring Boot 4 通用后端脚手架，配套独立 Vue 3 / TypeScript / Tailwind 工作空间。

> **开发基线：固定 Activiti 9.1.0-alpha.98。该预发布依赖已接受用于开发，但尚未批准生产使用或发布。** 不使用浮动版本，不切换流程引擎。

## 从哪里开始

- **前端仓库**：[askairo/twinkle-vue](https://github.com/askairo/twinkle-vue)
- **第一次在新电脑运行**：[从零启动指南](docs/new-machine.md)，包含双仓克隆、环境准备、本机配置、初始化、正式check及故障处理。
- **接入新业务**：[业务模块接入指南](docs/business-module.md)，包含分层/API、迁移/权限、前端路由/标签与共享能力。
- **验收状态**：现有环境已实际验证；空机/空依赖缓存、Docker及跨平台仍需独立演练，不能把文档或模板存在当成通过。

## 核心能力与边界

- 人员、公司/部门、岗位、角色、菜单、字典、配置、方法权限与字段脱敏。
- 完整安装：面向使用者提供[单份最终结构与种子](database/install.sql)，与 tip **B28≡install** 同字节；新空库由 Flyway 一次安装，总计 **67** 表（含管理表；含 `sys_menu.short_name`；一级种子短名 **示例 / 文件 / 组织**；业务功能示例/配置中心/Memo/todo_remind 等终态）。仓库只留最新完整快照；**Windows / Mac OrbStack 等已有受管库须强制 wipe 后再装**；禁往 install/tip B 尾部打补丁；禁业务 V* 叠旧。结构再变开 N+1。详[数据库与升级](database/README.md)。
- 通用申请：草稿、提交、单人/并行会审/或审、表达式整组跳过、上一/指定历史节点驳回、重提、完成与作废。多人任一驳回退回整轮，重新进入全员重审；有界范围及任务身份/并发规则见[多人审批](docs/multi-approval.md)。
- 业务功能示例：主从资料/资质、两级角色字典审批、退回修改重提、分页/同范围计数/授权/创建幂等，配套独立列表/详情编辑/审批弹框。配置与已验证边界见[业务功能示例样板](docs/example-onboarding.md)。
- 私有 MinIO：授权上传下载、短期签名链接、对象归属及显式业务关系检查，不开放匿名桶；容器部署时签发对外端点见 `TWINKLE_MINIO_PUBLIC_ENDPOINT`（详[初始化](docs/initialization.md)）。
- 业务功能示例异步导出与本人导出中心：按已应用筛选导出全部可见主记录，任务状态/失败闭环、MinIO私有文件与60秒授权下载链接；不受当前页限制，最多10万条，详[导出中心](docs/export-center.md)。
- [个人行动工作台与全局提醒](docs/workbench.md)：只显示本人正数待审批/待修改，按业务进入同范围列表；ERP式personParam服务端核验，root不代理。共享当前行动摘要，不再为首页扫描发起/已办历史；精确计数与活动ID交集仍有成本，不承诺大规模性能。
- 可选MCP默认关闭；启用后使用平台JWT、本人待办范围与目录权限。启用模式真实协议验收尚未完成，详[安全边界](docs/mcp.md)。
- 上下文感知并发、Excel、附件、业务编码、Quartz 等共享基础模块。即时/延迟执行器与存储流均使用当前入口，旧弃用兼容壳及非当前方案的动态表单测试接口已退役；历史表/迁移保留，见[迁移说明](docs/deprecated-retirement.md)。

本体的本地验证包括真实 MySQL、事务回滚、权限、审批、MinIO、Chrome、重复初始化及旧 Activiti8 数据/在途/JSON历史演练；不是生产、安全、全平台或全部旧工具/模板认证。派生工程必须单独验证，不能继承本体的通过结论。

## 固定平台

| 项目 | 开发基线 |
| --- | --- |
| JDK / Maven | JDK 25 LTS / Maven 3.9.x |
| Spring Boot / Activiti | 4.0.7 / 9.1.0-alpha.98 |
| MySQL / JDBC | 9.7 LTS（已实测9.7.4）/ Connector9.7.0 |
| 默认 HTTP / Spring cache JSON | Jackson3；旧第三方链仍保留Jackson2 |
| MyBatis-Plus | 3.5.16，暂不混入3.5.17的包名迁移 |

完整说明见[开发基线与兼容约束](docs/development-baseline.md)。

## 快速开始

准备可信 JDK25、Maven3.9.x、Node22.12+（推荐Node24 LTS），以及独立 MySQL9.7、Redis、MinIO。工具不安装系统软件、不修改全局环境、不注册服务。

**正式一键入口**是本仓 `scripts/bootstrap.{sh,ps1}` / `node scripts/twinkle.mjs`（`configure` → `doctor` → `up` → `check`）。仓库根 `compose.yml` 只编排 MySQL/Redis/MinIO 依赖，不含应用容器。 Mac 上维护者本机另有非 Git 目录 `twinkle-orbstack/up.mjs` 全栈编排（硬编码本机路径），**不是** clone main 即可用的官方交付物；不要把它写成跨机器脚手架入口。详[从零启动](docs/new-machine.md)。

```powershell
.\scripts\bootstrap.ps1 configure --java-home "D:\tools\jdk-25"
.\scripts\bootstrap.ps1 doctor
# 在本机编辑 .twinkle/env.json：选择独立数据库、端口与可信 Redis/MinIO 路径
.\scripts\bootstrap.ps1 up --local-deps
.\scripts\bootstrap.ps1 check
```

```sh
sh scripts/bootstrap.sh configure --java-home /opt/jdk-25
sh scripts/bootstrap.sh doctor
sh scripts/bootstrap.sh up --local-deps
sh scripts/bootstrap.sh check
```

- `TWINKLE_JAVA_HOME`仅对工具子进程生效；doctor核对java、javac和Maven实际JVM，不能用PATH的Java25掩盖Maven17。
- 本地秘密仅存被忽略的`.twinkle/env.json`，不要提交、分享、截图或放入前端`VITE_*`。
- Windows限制`.twinkle` ACL为当前用户和SYSTEM；Unix新文件使用600。
- MySQL9.7系列在建库前检查；不替换或升级原数据库，也不自动接管非Flyway非空库。
- `up`默认完整`mvn clean verify`；就绪需要本进程、数据库/迁移、管理员、流程及存储健康均通过。
- 已验证产物重启可用`up --skip-build --local-deps`；旧配置、密码与数据不重置。
- `stop`只停止身份确认的本工作区前后端，不删数据、不停其他应用或依赖。

`check`默认仅匿名读取已启动实例；`check --authenticated`才使用本机配置登录/退出核验会话与分页，并可能产生正常登录审计，不执行业务CRUD。它不启动/停止服务、不跟随HTTP重定向，详见从零指南。已有受保护实例不要在原目录重复up/build/stop，使用单独隔离环境。

默认前端5173，可用`--frontend-port`或`TWINKLE_FRONTEND_PORT`调整；后端由`TWINKLE_PORT`指定。前端通常是同级`twinkle-vue`，其他位置配置`TWINKLE_FRONTEND_DIR`。端口占用时失败关闭，不杀占用进程。

## 检查与生成

```sh
npm test
node scripts/twinkle.mjs build
npm run test:integration
# Only against an explicitly owned isolated 13384/18141 verification environment:
npm run verify:multi
npm run verify:init
node scripts/twinkle.mjs create --name my-app --package com.example.app --target <new-path> --dry-run
```

集成/写入式测试只接受专用验证库与端点，先阅读[初始化手册](docs/initialization.md)。默认构建不连接数据库；显式集成验证才运行真实服务测试。

Windows 上运行中的 JAR 会锁定默认构建产物。若需保持旧实例不动，可在已对齐 JDK25 的 Maven 环境运行 `mvn clean verify -Dtwinkle.build.directory=.twinkle/verify-build`，各模块构建到自己的忽略目录。默认仍是 `target`；隔离构建不会自动替换运行产物、启动应用或执行数据库迁移。

整项目派生不复制配置、密码、数据、Git、缓存或旧.vm；会重写Java包引用、模块名及独立数据库/桶/缓存默认值。业务生成器及Velocity已退出运行工程；AI/开发者新增业务直接遵循[业务接入指南](docs/business-module.md)、AGENTS.md与真实样例，不维护另一套生成模板。

## 文档与安全

[初始化](docs/initialization.md) · [Excel契约](docs/excel.md) · [导出中心](docs/export-center.md) · [工作台](docs/workbench.md) · [MCP](docs/mcp.md) · [数据库与升级](database/README.md) · [开发基线](docs/development-baseline.md) · [架构](docs/project.md) · [约定](AGENTS.md)

保留第三方许可及版权。官方SQL及项目自有补充迁移来源见[第三方说明](database/THIRD-PARTY-NOTICES.md)。当前快照扫描不等于Git历史、所有依赖、许可证或生产安全认证；已有历史不自动重写。参见[LICENSE](LICENSE)。

## English

Twinkle is a Java25 / Spring Boot4 scaffold with a separate Vue/TypeScript/Tailwind workspace. Activiti9.1.0-alpha.98 is a fixed **development-only** baseline, not production-approved. Initialization preserves existing configuration, credentials, data and process versions. Tests against new instances do not substitute for legacy-data migration verification or cross-platform certification.
