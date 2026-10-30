# 新电脑从零启动 Twinkle

目标：只依赖两个远程仓库、明示的开发工具及本机私有配置，启动一个**新的开发环境**。不复制原电脑`.twinkle`、数据库、账号、对象文件或服务；恢复旧数据是另一项迁移工作。

> 当前为Java25 / Boot4 / 固定Activiti9.1.0-alpha.98开发基线，非生产发布。业务代码由 AI/开发者按仓库规范手写接入；**Generator 已退役**，不要再走生成器 UI/API/模板路径。空库首次安装使用完整 [`database/install.sql`](../database/README.md)（与 `db/install` 的 **B24** 同字节；对齐 V24 终态）；已有受管开发库用 Flyway 增量（含 `V13__retire_code_generation` 清理 `gen_*`），**不要**把开发补丁当首次安装教程，也不要恢复生成器表。
>
> **复现边界（2026-10-28 核对）**：Windows 仍是日常开发主平台。Mac Apple Silicon + OrbStack 上，本机已有工具链/镜像/产物缓存前提下，本地 `twinkle-orbstack/up.mjs` 全栈容器曾部署并通过正式 `check`（5 项匿名只读）。这**不是**「全新空机、空依赖缓存、仅凭远程仓库从零」认证，也不能把暖缓存成功说成空机通过。详见下方「Mac Apple Silicon + OrbStack」专节。

> **一键部署诚实边界**：正式公开入口是 `scripts/bootstrap.*` / `node scripts/twinkle.mjs`（+ 可选 `deps`/`deps-local`）。 `~/Projects/twinkle-orbstack/up.mjs` 仅维护者本机编排、**非 Git 交付物**；仓库 `compose.yml` 不含前后端应用。理想态与差距见脚手架整洁度调研（G3–G5），本手册不承诺可移植全栈 compose。

## 1. 准备工具与两仓目录

预先安装可信发行的Git、Node22.12+（推荐24 LTS）、JDK25、Maven3.9.x。工具链脚本只检查和为子进程选择JDK，不自动安装系统软件、修改全局JAVA_HOME、降低执行策略或注册Windows服务。依赖下载需要网络及仓库访问权限；不要把GitHub Token放在clone URL。

```text
workspace/
  twinkle/       后端、迁移、启动工具
  twinkle-vue/   Vue3/TypeScript/Tailwind前端
```

```sh
git clone https://github.com/askairo/twinkle.git
git clone https://github.com/askairo/twinkle-vue.git
cd twinkle
npm ci
```

前端不是同父目录时，在后端私有配置中设置`TWINKLE_FRONTEND_DIR`为绝对路径。不要只克隆后端就期待前端已经存在。

## 2. 生成本机配置并核对版本

在后端目录执行，将示例JDK路径替换为**实际JDK25绝对目录**：

```powershell
node scripts/twinkle.mjs configure --java-home "D:\tools\jdk-25"
node scripts/twinkle.mjs doctor
```

macOS/Linux使用实际JDK目录，同样可执行Node命令；也可使用`sh scripts/bootstrap.sh`。Windows包装入口为`.\scripts\bootstrap.ps1`；如果PowerShell策略拒绝脚本，可先`npm ci`再使用本文Node入口，不要求修改系统策略。

`configure`生成`.twinkle/env.json`及随机数据库/Redis/MinIO/JWT/管理员秘密，**已有文件不覆盖**。默认后端8080、前端5173、MySQL13306、Redis16379、MinIO19000/19001；新配置可用`--port`、`--frontend-port`、`--db-port`、`--redis-port`选空闲端口，既有配置需在本地明确编辑。

不要打印/上传这个JSON。管理员登录密码只在该本机文件，文档和仓库没有通用密码。新配置不会恢复旧管理员密码；已有账号不会被启动工具重置。

Unix新文件按600创建。Windows在**新建且由本人拥有的目录**可手动限制ACL（先理解命令；不是运行软件的自动副作用）：

```powershell
$me = [System.Security.Principal.WindowsIdentity]::GetCurrent().Name
icacls .twinkle /inheritance:r /grant:r "$($me):(OI)(CI)F" "SYSTEM:(OI)(CI)F"
```

Doctor会核对java、javac和Maven实际JVM，不能仅用PATH里的Java25掩盖Maven仍运行旧Java。它不连接或初始化数据库。

## 3. 二选一准备依赖

### A. 已有服务或可信本地二进制

准备独立MySQL9.7、Redis及MinIO。不要原地升级旧MySQL、共用旧版本数据卷，或把本项目原始Redis键空间混进其他项目。推荐专用Redis实例；默认启动不能被理解为自动隔离已有共享Redis。

MySQL管理员在选定**开发实例**手动创建专用账号并授予仅目标schema权限。下面只是需替换占位符的SQL范例，不是脚本自动执行的命令；密码从本机配置私下取用，不放入聊天、CLI参数或Git：

```sql
CREATE USER 'twinkle'@'127.0.0.1' IDENTIFIED BY '<LOCAL_RANDOM_DB_PASSWORD>';
GRANT ALL PRIVILEGES ON `twinkle`.* TO 'twinkle'@'127.0.0.1';
```

不要把上例对已有账号重复执行或赋予全局`*.*`权限；若服务已有账号，改用该环境的最小权限方案。Flyway初始化需目标schema的DDL/DML权限；运行工具拒绝接管非Flyway非空库。

在私有JSON中对齐实际服务地址/端口及凭据：

| 配置 | 含义 |
|---|---|
| `TWINKLE_MYSQL_HOST/PORT/DATABASE/USER/PASSWORD` | 实际9.7实例、独立schema及专用账号；不用root作为应用账号 |
| `TWINKLE_REDIS_HOST/PORT/PASSWORD` | 实际独立Redis及认证 |
| `TWINKLE_MINIO_ENDPOINT/ACCESS_KEY/SECRET_KEY` | 实际对象存储API与认证，不是console端口；容器内 put/get 可用服务名（如 `http://minio:9000`） |
| `TWINKLE_MINIO_PUBLIC_ENDPOINT` | 签发短时下载 URL 用的对外端点；空则回退到 `TWINKLE_MINIO_ENDPOINT`。Compose/OrbStack 容器部署默认 `http://127.0.0.1:${TWINKLE_MINIO_PORT:-19000}`；不改桶公开策略、不把签名 URL 写入日志 |
| `TWINKLE_MINIO_REGION` | 可选 S3 region。自定义/非默认 region 部署须显式配置；空则内部 client 由 SDK 对可达 endpoint 探测，Docker 下 public≠internal 签发回退 `us-east-1` 以保持离线签名 |
| `TWINKLE_STORAGE_BUCKET` | 本项目私有桶，身份须具备必要创建/读写权限或预建桶 |
| `TWINKLE_REDIS_COMMAND / TWINKLE_MINIO_COMMAND` | 仅本地二进制路线需要，设置可信安装路径 |
| `TWINKLE_MINIO_CONSOLE_PORT` | 本地MinIO控制台端口，与API端口不同 |

服务已由系统/管理员运行时，后面直接`up`。若需启动已准备的Redis/MinIO二进制，可先执行：

```sh
node scripts/twinkle.mjs deps-local
```

这个命令不安装MySQL、不下载二进制、不注册服务；不覆盖已有Redis认证，不停止端口占用者。MinIO具体固定版本/本地构建边界见[初始化手册](initialization.md)。

### B. Docker开发模板（尚未实机认证）

自行安装并启动Docker及Compose插件。确认配置指向新开发目标、端口空闲，首次创建依赖：

```sh
node scripts/twinkle.mjs deps
```

Compose从本机配置注入随机秘密，创建独立项目/持久卷/数据库账号，只暴露回环端口。该路线不接受root应用连接、旧3306接管或远程依赖。固定镜像能否在新机器当前网络获取属于待演练项，不承诺模板即通过。

Compose首次初始化MySQL时设置`lower_case_table_names=1`，让Linux容器内迁移创建的大写Activiti表名与Activiti发出的小写查询兼容。该MySQL选项必须在数据目录首次初始化前确定；已有卷不能原地切换，需用新的隔离卷重新初始化，不能删除或覆盖其他项目的数据卷。

开发依赖容器使用`restart: unless-stopped`，OrbStack/Docker 重启后会恢复运行。**仓库根 `compose.yml` 只含 MySQL/Redis/MinIO**；应用本身仍由主机上的 `node scripts/twinkle.mjs up` 启动。Mac 上另有一份**本机私有、不进 Git** 的全栈编排（含 backend/frontend 容器），见下一节，不要把两条路线混称。

已有依赖运行后日常只启动应用，不重复`deps`；它遇到占用端口会拒绝。失败时检查Docker/标签/网络/端口，不用删除卷或关闭守卫来重试，不运行`down -v`。


## 3.1 Mac Apple Silicon + OrbStack（已部分验证，非空机认证）

适用：本机已安装 OrbStack（Docker 兼容）、已有 JDK25 / Node / **Maven 3.9.x**，且后端/前端仓库已在本机检出并可构建产物。

### 已在本机核对过的事实（2026-10-28，Asia/Shanghai）

| 项 | 事实 |
|---|---|
| 基线 SHA | 后端 `main` `45c34e8`；前端 `main` `e0ad341`（Generator 退役与完整安装交付） |
| 本机入口目录 | `/Users/xiadingsheng/Projects/twinkle-orbstack`（**不是 Git 仓库**；含硬编码本机绝对路径，不可直接当跨机器模板推送） |
| 启动脚本 | `node /Users/xiadingsheng/Projects/twinkle-orbstack/up.mjs`：校验 compose → 拉起 MySQL9.7（`lower_case_table_names=1`）/Redis/MinIO/backend/frontend → 再跑仓库 `scripts/twinkle.mjs check` → 抽查前端 `theme.js` |
| 正式只读检查 | 对已运行栈执行 `node scripts/twinkle.mjs check`：**5/5 PASS**（health / 匿名拒绝 / ApiResult 模型 / 前端 HTML / 代理模型；`authenticated=false`） |
| 工具链坑 | Homebrew 默认 `mvn` 曾为 **3.10.0**；仓库 Enforcer 与 `doctor` **只接受 Maven 3.9.x**（`[3.9,3.10)`）。系统 PATH 上的 3.10 会使 `doctor` 失败。请改用本机安装的 3.9.x，并让 PATH/`mvn` 实际指向它；私有目录里若已有 `.twinkle/tools/apache-maven-3.9.11`，仍须保证 `doctor` 探测到的是 3.9，而不是 Homebrew 3.10 |
| JDK | 私有配置 `TWINKLE_JAVA_HOME` 指向 JDK25（例如 Homebrew `openjdk@25`）。默认 `java -version` 仍可能是 17——以 `doctor` 与项目子进程为准，不要只改系统默认 |
| 安装语义 | 新空库走完整 `install.sql` / **B24**（67 表含管理表）；Generator 相关菜单与 `gen_*` 表由 V13 退役，**不要**再找生成器入口；**禁止**往旧 B/`install.sql` 尾部追加功能补丁 |

### 与 Windows / 仓库 deps 路线的差异

1. **Windows 日常**：`configure` → 已有服务或 `deps`（仅依赖容器）→ 主机 `up` 启前后端。
2. **仓库 `compose.yml`**：只编排依赖；注释也面向 macOS/OrbStack 的表名大小写，但**不含**应用容器。
3. **`twinkle-orbstack`**：本机私有全栈（backend 镜像构建上下文指向已打包的 `twinkle-admin/target`，frontend 指向 `twinkle-vue/dist`）。先在本机构建 JAR/`dist`，再 `up.mjs`；不是「clone 后一条命令从源码空缓存装完」。
4. 编排里的绝对路径、MinIO 临时镜像（`bitnamilegacy/minio:…`）等属于本机权宜，**未**提升为远程仓库正式交付物。

### 明确未宣称 / 未认证

- 全新空机（未预装 OrbStack/JDK/Node/Maven、空 Maven/npm 缓存、无既有镜像层）从零验收。
- 仅凭 GitHub 远程内容、不依赖本机私有 `twinkle-orbstack` 与硬编码路径的可重复全栈容器交付。
- Windows 上真实 Docker Desktop 从零拉镜像验收。
- 把当前暖缓存、已存在 volume、已构建 `target`/`dist` 上的成功，说成空机或空缓存证明。
- 恢复 Generator / 生成器 UI 作为接入路径。

需要另一次「空机/空缓存」演练时，须单独授权新隔离卷与下载边界；本手册不自动执行。

## 4. 初始化并启动前后端

配置和依赖就绪后，在后端目录：

```sh
node scripts/twinkle.mjs up
node scripts/twinkle.mjs check
```

`up`默认完整构建，再启动Flyway、缺失管理员/流程及前端。前端缺依赖时自动按lockfile安装；非同级路径须设置`TWINKLE_FRONTEND_DIR`。空库由Flyway一次执行完整安装脚本 **B24**（与 `database/install.sql` 同字节），总计67表（66应用/引擎 + Flyway 管理表；对齐 V24：相对 V23 省略 RuoYi 监控菜单 109/111–114 及按钮 1046–1048（保留系统监控父目录与 Job）；相对 V22 已省略死表 `biz_exchange_rate`/`biz_syn_record`；相对 V21 已省略 `sys_notice` 及通知菜单/字典；相对 V20 已省略 `sys_user_supplier`；业务功能示例/配置中心/Memo/todo_remind 等）；已有受管库只跑尚未应用的 Flyway V*，不重放快照。交付SQL见[完整安装](../database/README.md)，**不需要逐个执行开发补丁，也不要手工导入历史业务SQL，更不要往 install 尾部打补丁**。

打开本机`http://127.0.0.1:5173`（或配置前端端口），用本机配置的管理员登录；后端默认`http://127.0.0.1:8080`。如需开发者API文档，可打开后端`/swagger-ui.html`。

`check`是新的正式读取式诊断：默认不登录，不创建/停止进程，验证健康、匿名请求被拒绝、ApiResult/PageResult模型、前端HTML及代理模型集合。它不需要本机临时fixture脚本。只查后端或显式端口：

```sh
node scripts/twinkle.mjs check --no-frontend
node scripts/twinkle.mjs check --port 8080 --frontend-port 5173
node scripts/twinkle.mjs check --help
```

需要核验真实管理员会话/分页时**显式选择**：

```sh
node scripts/twinkle.mjs check --authenticated
```

登录凭据来自本机配置，不支持密码/Token参数；目标后端端口必须与配置一致，不把原实例凭据发送给另一个覆盖端口。不重试/绕过验证码，不改账号或安全设置；验证码开启时可先只用匿名检查并手工浏览器登录。该模式无业务CRUD，但会产生正常登录审计/会话写入，结束时只退出自己创建的会话。

非默认配置文件可用`check --config <本机JSON路径>`；内容不会输出。所有请求仅回环地址且拒绝重定向，不能把这个开发检查命令当远程生产巡检。

## 5. 从“能登录”到“业务能办理”

基础系统启动不等于普通账号已获业务权限。先按业务创建账号、角色并明确授权；业务功能示例审批读取`workflow_role`字典的`bizExample_review_role`/`bizExample_approve_role`。V20起空白项种子落到默认 bootstrap 账号`admin`（可在配置中心改成其他有效账号；已配置非空值不被覆盖）。见[业务功能示例样板](bizexample-onboarding.md)。

新业务从[业务模块接入指南](business-module.md)进入，不复制临时验证账号/数据，不绕开权限守卫，也不为每个模块另造文件/审批/导出系统。

## 6. 验证、日常使用与故障处理

- 工具单测：后端`npm test`；Java验证：`node scripts/twinkle.mjs build`（clean verify，不用于运行中受保护产物目录）。
- 前端：`npm ci`、`npm test`、`npm run build`。
- 公共Chrome只读验收：安装本机Chrome，在前端执行`npm run test:e2e -- --read-only`；非同级后端/非默认UI需设置`TWINKLE_BACKEND_DIR`/`TWINKLE_UI_URL`。它读取正式启动产生的本机env/runtime记录，会登录和退出，不是零审计写入；不要拿它指向另一套环境。
- 写入式集成/审批/文件测试另需专用`_verify_`/`_accept_`库和明确授权，见[初始化守卫](initialization.md)，不是新手启动的必要步骤。

| 情况 | 处理 |
|---|---|
| JDK/Maven JVM不匹配 | 修改私有JDK选择，doctor重新确认；不改系统环境凑版本 |
| Maven 3.10.x / 非 3.9 | Enforcer 与 doctor 拒绝；安装并用 PATH 指向 Maven 3.9.x。Homebrew 当前若给出 3.10，不能当作已通过 |
| 端口占用 | 核对占用者；为新环境选空闲端口，不杀其他实例 |
| MySQL拒绝连接/认证 | 核对服务、实际9.7、专用账号/目标schema授权与JSON；不改其他库 |
| MinIO健康但应用未UP | 核对API端口、实际认证和桶权限；不开放匿名桶绕过 |
| npm/Maven/镜像下载失败 | 检查网络及可信仓库/固定版本；已有缓存成功不是空缓存证明 |
| 登录失败/验证码开启 | 不自动重置或关闭安全设置；用正确账号手工登录核对 |
| 页面空白/代理错误 | 核对两仓目录、前端端口及目标后端；check检查模型集合 |

只在**自己新建的普通开发工作区**日常执行`up/start/stop`。`up`默认会clean构建并停止该工作区记录的后端，不能用于替换已有受保护预览。运行中的JAR可能锁定；需要保留实例时必须另用隔离输出/端口和单独运行记录，不用“删target”解决。

`configure`不覆盖，重复初始化不重置已有账号/配置/流程；已验证产物可`up --skip-build`，前提是你确知该包与源码匹配。`stop`只停身份确认的本工作区应用，数据库/Redis/MinIO数据保留；本手册不提供清库/恢复原电脑数据命令。
