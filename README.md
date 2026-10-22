# ✦ Twinkle

**Build something bright.**

一个基于 Java 17 / Spring Boot 3 的通用脚手架，配套现代 Vue 3 / TypeScript / Tailwind CSS 4 工作空间。

## 已验证的开发闭环

- 人员、公司/部门组织树、岗位、角色、菜单、字典、配置和权限。
- 干净 Flyway 初始化：41 张应用基础表、25 张 Activiti 引擎表、Flyway 历史表，共 67 张。
- 首次管理员随机密码与 BCrypt 散列；重复运行不重置账号、不重复种子。
- 通用申请：草稿、提交、表达式跳过、上一/指定历史节点驳回、重新提交、审批结束和作废。
- 私有 MinIO：上传、授权下载、短期签名链接；默认不开放匿名桶。
- 上下文感知并发、分片工具、Excel、附件、业务编码、Quartz 与代码生成基础模块。

**验证范围是本地开发环境，不等于生产就绪。** 当前已通过 Java 21 项测试、工具 12 项测试、前端 6 项测试、12 组真实接口场景、7 组真实浏览器场景与初始化幂等验证。Docker、真实 macOS/Linux、复杂并行会签以及所有存量工具接口未做全量验收。

## 快速开始

准备 Java 17、Maven 3.9+、Node 22.12+（推荐 Node 24 LTS）。后端和 `twinkle-vue` 通常放在同级目录；其他位置可在本地配置设置 `TWINKLE_FRONTEND_DIR`。

```powershell
.\scripts\bootstrap.ps1 doctor
.\scripts\bootstrap.ps1 configure
# 本机编辑 .twinkle/env.json，配置已有 MySQL 和本地 Redis/MinIO 二进制路径
.\scripts\bootstrap.ps1 up --local-deps
```

```sh
sh scripts/bootstrap.sh doctor
sh scripts/bootstrap.sh configure
sh scripts/bootstrap.sh up --local-deps
```

- 凭据只存被忽略的 `.twinkle/env.json`；不要提交、截图或分享该文件。
- 已有 MySQL 仅创建/使用配置指定的独立数据库，不修改其他库。
- `up` 默认执行 `mvn clean verify`，等待真实数据库、管理员、流程、存储和 HTTP 健康后才报告成功。
- 首次缺少项目依赖时安装锁定的 npm 依赖；不会自动安装系统软件或注册系统服务。
- 已完成构建的开发重启可用 `up --skip-build --local-deps`。
- `stop` 只停止身份核验后的本工作区前后端进程；保留数据库、存储和依赖。

默认前端 `http://127.0.0.1:5173`；后端端口由 `TWINKLE_PORT` 指定。以启动输出为准。管理员账号为本地 `TWINKLE_ADMIN_USERNAME`，初始密码见 `TWINKLE_ADMIN_PASSWORD`，不内置公开演示密码。

## 数据库与验证

[数据库说明](database/README.md) · [初始化手册](docs/initialization.md) · [架构与共享能力](docs/project.md) · [开发约定](AGENTS.md)

```sh
npm test
npm run verify:init
```

写入式接口/浏览器测试仅允许显式命名的 `_verify_` / `_accept_` 隔离库，不能指向主工作库或生产库。主工作区可使用浏览器测试的 `--read-only` 模式。

本机实际使用 MySQL 5.7 验证；脚本采用 5.7/8.4 兼容语法，推荐新部署使用 MySQL 8.4 LTS。不要为运行脚手架擅自升级已有数据库。

## 安全与品牌

产品品牌为 **Twinkle**。旧业务示例与硬编码演示账号已移出；不把公司标识、私有端点、真实人员或秘密配置作为模板数据。内置审计输出仅包含文件路径和规则，不显示秘密值。

第三方许可证及必要版权保留。Activiti 官方 SQL 的来源及 Apache 2.0 许可见 [数据库第三方声明](database/THIRD-PARTY-NOTICES.md)。已有 Git 历史未重写，公开发布前仍需历史、数据、依赖与许可复核，详见 [LICENSE](LICENSE)。

---

## English

Twinkle is a modular Spring Boot scaffold with a Vue / TypeScript / Tailwind workspace. Clean database provisioning, private MinIO storage, reusable approval flows and the core administration screens have been exercised against real local services and Chrome, not mocked success responses.

Initialization is non-destructive and repeatable. Credentials stay in ignored local configuration. The tested local-development scope is documented above; it is not a production-readiness or cross-platform certification.
