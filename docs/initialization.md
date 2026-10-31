# Twinkle 初始化与运行

> 首次使用先读[新电脑从零启动](new-machine.md)，接业务读[模块指南](business-module.md)。固定Activiti9.1.0-alpha.98开发基线，不用于生产发布。矩阵见[development-baseline.md](development-baseline.md)。当前安装 tip：**B27≡install** / wipe；演变叙事不在本页展开。

## 1. 本地配置与工具链

`configure`只在缺失时创建`.twinkle/env.json`，重复不覆盖；非法端口/JDK路径不写配置。

```powershell
.\scripts\bootstrap.ps1 configure --java-home "D:\tools\jdk-25" --port 18081 --frontend-port 5174
.\scripts\bootstrap.ps1 doctor
```

Shell入口为`sh scripts/bootstrap.sh`。Node22.12+（推荐24 LTS）、JDK25、Maven3.9.x；无需修改全局JAVA_HOME/PATH。项目选择顺序为`TWINKLE_JAVA_HOME`、显式`TWINKLE_JAVA_COMMAND`对应JDK、已有JAVA_HOME/PATH；存在冲突时实际版本检查拒绝，不默默混用。

Doctor不连接数据库，核对java/javac/Maven实际JVM。普通build/test和init构建在子进程选择项目JDK；start及`--skip-build`仍校验运行Java。直接调用Maven也受Enforcer约束；工具可用不等于版本正确。

主要字段：

- `TWINKLE_JAVA_HOME`：可信JDK25绝对路径；`TWINKLE_JAVA_COMMAND`为可选Java可执行文件路径，不接受命令行参数。
- `TWINKLE_MYSQL_HOST/PORT/DATABASE/USER/PASSWORD`：独立MySQL9.7与仅目标schema权限账号；不直接照搬root连接。
- `TWINKLE_REDIS_HOST/PORT/PASSWORD/COMMAND`：独立Redis及可信可执行文件路径。默认原始键空间不应跨项目共用。
- `TWINKLE_MINIO_ENDPOINT/ACCESS_KEY/SECRET_KEY`、`TWINKLE_STORAGE_BUCKET`：私有MinIO；`TWINKLE_MINIO_COMMAND`可指定可信本地二进制。容器内 API 可用服务名；签发对外端点见下一项。
- `TWINKLE_MINIO_PUBLIC_ENDPOINT`：可选。签发短时下载链接使用的浏览器可达端点；空则与 `TWINKLE_MINIO_ENDPOINT` 相同（本机非容器可省略）。Docker/OrbStack 中 backend 连 `http://minio:9000` 时，对外默认 `http://127.0.0.1:${TWINKLE_MINIO_PORT:-19000}`。签名绑 endpoint，禁止事后改写 host；桶保持私有，默认有效期仍约 60s。
- `TWINKLE_MINIO_REGION`：可选。自定义/非默认 region 须显式设置；空则内部 put/get 由 SDK 探测可达 endpoint 的 region，容器内对不可达 public 签发时回退 `us-east-1`（仅离线签名兜底）。
- `TWINKLE_MINIO_CONSOLE_PORT`：可选，默认API端口+1；API/console必须不同，不能固定占用另一个实例19001。
- `TWINKLE_PORT`、`TWINKLE_FRONTEND_PORT`、`TWINKLE_FRONTEND_DIR`：后端/前端端口及非同级前端路径。
- `TWINKLE_ADMIN_USERNAME/PASSWORD`、`TWINKLE_TOKEN_SECRET`：首次管理员及独立环境JWT秘密。本地脚手架默认管理员为 `admin`/`admin`，方便初始化登录；存在账号不重置密码。

不通过CLI传密码，不放入VITE_*、截图或源代码。Unix新文件600，Windows应将`.twinkle` ACL限当前用户和SYSTEM；脚本不宣称POSIX mode可替代Windows ACL。

## 2. 已有服务与本地二进制

```sh
node scripts/twinkle.mjs up --local-deps
```

直接使用Node入口前先在后端执行`npm ci`；PowerShell/Shell包装入口只在init/start/up时自动补装锁定依赖。提前准备独立MySQL9.7、专用库/账号、可信Redis/MinIO二进制；工具不自动安装MySQL、下载任意程序、注册服务或改远程机器。MinIO默认路径`.twinkle/bin/minio[.exe]`，也可在本地配置指定。

本地依赖只管理回环地址。Redis认证失败且端口占用时拒绝，不改已有redis.conf或替换进程；MinIO启动前检查API和console端口。已可用服务不覆盖。MinIO健康检查不能代替最终私有桶认证；应用最终就绪还要通过存储健康。

验证曾使用从官方固定标签`RELEASE.2025-09-07T16-13-09Z`构建的便携MinIO；这不是脚本自动下载/构建能力，也不是系统安装。

## 3. Docker开发模板（可选，未做实机验收）

配置好本地秘密后运行`deps`，再`up`。模板固定MySQL9.7.4、Redis7与MinIO标签；仅回环端口和持久卷，不假设镜像内有curl。

Docker项目按工作目录派生独立标识，MySQL使用新的mysql97卷名，不把旧MySQL8卷直接挂进9。工具拒绝root连接、3306、远程目标及端口占用，不停止/重建其他项目。已有旧服务/数据使用已有服务路线，不以`deps`作为原地升级命令。改配置或已有容器需要先人工核对，不自动清卷或修复数据库。

MinIO容器端口由endpoint与console设置传入；已有TLS服务不由这个HTTP开发模板接管。Docker失败或部分创建不等于就绪，不能用此模板声称生产或跨平台通过。

## 4. 初始化顺序与安全

1. 校验适用JDK/编译器/Maven；旧JDK在启动依赖或写数据库前失败。
2. 按显式`--local-deps`检查/准备本工作区依赖并认证；不杀占用者。
3. 查询MySQL实际版本，9.7策略在任何CREATE之前检查；仅创建指定schema，非Flyway非空库拒绝接管。空库一次执行完整安装资源 **B27**（与 `database/install.sql` 同字节），不逐个重放开发补丁，也**禁止**往 install/tip B 尾部追加。**已有受管库（Windows / Mac OrbStack 等）须强制 wipe 后再装**；不提供旧链 V* 升级。人工导入及官方baseline步骤见[完整安装说明](../database/README.md)。
4. 默认完整`mvn clean verify`，不以旧target包或模块缓存假装新构建。
5. 启动并核验本进程存活、HTTP健康、迁移、管理员和定义存在；MinIO仅创建缺失私有桶，不改既有策略/对象。
6. 已有账号/密码/配置/数据/流程版本保留；没有reset/drop/repair默认命令。
7. 前端安装锁定依赖、按指定端口代理当前后端，不传本地数据库配置给前端进程。

记录`.twinkle/initialization.json`、`*-runtime.json`及本地日志。日志/结果不应含秘密。Windows进程退出与端口释放可能有短窗口；占用时仍失败关闭，确认本任务端口释放后重试，不扩大进程清理范围。

## 5. 日常与验证命令

| 命令 | 含义 |
| --- | --- |
| doctor / configure / audit | 工具实际版本、幂等本地配置、路径/规则形式审计 |
| check | 已运行回环实例的匿名健康/拒绝访问/API模型/前端代理检查；显式--authenticated才登录及核验会话/分页，不执行CRUD |
| build / test | 项目JDK下完整clean verify / 单测，不自动连真实数据库 |
| integration | `clean verify -Pcompatibility-it`，显式真实服务集成 |
| init / up | 后端初始化 / 加前端；已验收产物可`--skip-build` |
| start / frontend | 现有产物或前端，start仍检查运行JDK和DB版本 |
| stop | 只停本工作区身份确认的前后端；依赖/数据保留 |
| deps-local / deps | 已有可信二进制 / 新开发Docker依赖，不是版本升级命令 |

```sh
npm test
node scripts/twinkle.mjs build
npm run test:integration
npm run verify:init
npm run smoke
```

`check --port <后端端口> --frontend-port <前端端口>`可匿名检查明确的本机实例，`--no-frontend`只检查后端。`--authenticated`要求目标端口与私有配置一致，凭据只能来自本机配置（可用`--config <文件>`选择），不接受密码参数，不绕过验证码；会产生正常登录审计/会话写入并只退出本次会话。开发检查依赖公开health/API文档，不用于改变生产安全策略。

Java默认构建只运行单元测试；`compatibility-it`才显式启用真实IT，旧`boot4-spike-it`作为有效别名保留，不能因改名静默漏跑。测试在Spring刷新/Flyway前校验专用schema前缀、回环MySQL13384、Redis17379和MinIO19100；普通工作库/其他端点会被拒绝。不要关闭guard去测真实业务库。

Smoke和浏览器写入测试要求`_verify_`/`_accept_`库并核对实际运行目标。前端可用`test:e2e -- --read-only`做只读检查。验证不是清理用户数据的授权。

## 6. 新项目生成

```sh
node scripts/twinkle.mjs create --name my-app --package com.example.app --target <new-path> --dry-run
```

实际生成先审计，不覆盖现有目录/源目录，不跟随符号链接，不复制`.git/.twinkle/node_modules/target`、环境文件或数据。Java文本包引用、模块名、独立数据库/桶/缓存默认值被重写；新项目仍需配置独立服务、随机秘密与专属端口并重新验证。

目前是从Twinkle模板派生后端项目；派生项目再次充当任意模板、全部业务生成模板、前后端成对生成、多平台与生产并非本轮承诺。
