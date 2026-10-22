# Twinkle 初始化与运行

## 1. 配置

运行 `scripts/bootstrap.ps1 configure`（Shell 使用 `sh scripts/bootstrap.sh configure`）。只在缺失时创建 `.twinkle/env.json`，重复不覆盖，端口与标识符先校验。

主要本地字段：

- `TWINKLE_MYSQL_HOST/PORT/DATABASE/USER/PASSWORD`：已有 MySQL；初始化只操作专用库。
- `TWINKLE_REDIS_HOST/PORT/PASSWORD`、`TWINKLE_REDIS_COMMAND`：已有隔离 Redis 或本地可执行文件。
- `TWINKLE_MINIO_ENDPOINT/ACCESS_KEY/SECRET_KEY`、`TWINKLE_STORAGE_BUCKET`：私有 S3 存储。
- `TWINKLE_MINIO_COMMAND`：可选，本地 MinIO 路径，默认 `.twinkle/bin/minio[.exe]`。
- `TWINKLE_ADMIN_USERNAME/PASSWORD`：首次管理员，随机生成，不回显。
- `TWINKLE_TOKEN_SECRET`：随机 JWT 密钥，不与其他环境共用。
- `TWINKLE_PORT`：应用端口；`TWINKLE_FRONTEND_DIR`：非同级前端目录。

不要通过 CLI 参数传密码，不要将秘密放入前端 VITE_*。Unix 新配置文件权限为 600；Windows 应将文件 ACL 限制为当前用户与 SYSTEM。当前已配置机器的凭据文件已做此限制。

## 2. 依赖路径

### 已有 MySQL + 本地 Redis/MinIO

```powershell
.\scripts\bootstrap.ps1 up --local-deps
```

不安装系统软件、不注册服务、不修改远程服务器。Redis 和 MinIO 使用本工作区数据目录及回环监听；已有可用依赖不会被覆盖。需事先准备可信二进制并设置路径。

MinIO 社区 Windows 预编译下载已撤下。本次验证机器使用固定官方源码标签 `RELEASE.2025-09-07T16-13-09Z` 构建本地二进制；这不代表脚本会自动下载或执行任意第三方二进制。服务独立运行，不修改数据库服务器。

### Docker（可选，当前机器未执行）

默认配置为 MySQL 8.4 / Redis 7 / MinIO，运行 `deps`，再运行 `up`。Compose 仅监听回环地址并保留数据卷；MinIO 就绪由 Node 从外部健康检查，不假设镜像内含 curl。若配置使用现有 root 数据库连接，工具拒绝用 Docker 替换它。

## 3. 初始化流程

1. 检查配置、依赖认证和存储健康。
2. 验证数据库标识，创建独立库；拒绝接管非 Flyway 管理的非空库。
3. 默认 `mvn clean verify`；避免跨模块常量内联及旧打包产物导致伪验证。
4. 启动后等待本进程存活、HTTP 健康、Flyway 成功、管理员和流程定义实际存在。
5. MinIO 仅创建缺失的私有桶，既有桶不改变权限和内容。
6. 管理员存在则保留原密码；流程定义存在则不反复部署。
7. 安装缺失的锁定前端项目依赖，启动真实 Vite 代理，不向前端进程传本地数据库凭据。

成功记录 `.twinkle/initialization.json`；进程记录 `*-runtime.json`；日志为 `.twinkle/backend.log`、`frontend.log` 等。凭据不进入这些结果文件。

## 4. 日常命令

- `doctor`：工具链检查，不访问数据库。
- `configure`：幂等创建本地配置。
- `deps-local`：启动已有本地 Redis/MinIO 二进制。
- `init`：迁移、构建、后端启动和实际验收。
- `up`：init + 前端；已验证产物可加 `--skip-build`。
- `start` / `frontend`：分别启动现有产物或前端。
- `stop`：仅停止已核验命令身份的本工作区前后端，不删库、不停其他应用。
- `audit`：只输出命中路径与规则，不输出秘密。

端口被占用时拒绝启动，不杀占用进程，也不把其他应用的健康响应当成功。改变端口后前端代理会重启并对齐。

## 5. 验证

```sh
npm test
npm run verify:init
```

verify:init 验证重复启动不重复基础数据、不重置管理员、不重复后端、不改本地配置，非法输入安全失败。

写入式 `npm run smoke` 只允许明确命名的 `_verify_` / `_accept_` 库，并核对正在运行的实例确实使用该库；覆盖人员/角色/组织/菜单/字典/配置、验证码开关、私有存储、完整审批/驳回与权限。验证样例仅留在新建隔离库，不清理用户原有库。

前端 `npm run test:e2e` 同样限制隔离库；主工作库使用 `npm run test:e2e -- --read-only`。浏览器测试会真实操作配置、部署流程和申请，仅应在验证库运行。

## 6. 派生工程

`create --name my-app --package com.example.app --target <new-path> --dry-run` 可先规划后端输出。实际生成先过审计，不覆盖现有目录，不跟随符号链接，不复制机器配置/Git/缓存。

当前完整验收对象是 Twinkle 本体；派生新名称工程及前后端成对生成尚未完成端到端认证，不能把本体启动验收当作派生工程验收。

## 7. 边界

已验证 Windows + 本地 MySQL + 本地 MinIO。Shell、Docker、8.4 实机和复杂并行会签仍未验证。MinIO 默认禁用远程 URL 导入；阿里专属预览/图像处理与旧分片上传不是本次验证能力，不能伪装成通用 MinIO 功能。
