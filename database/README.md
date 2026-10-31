# Twinkle 完整安装脚本

面向首次使用者的交付文件是 [`install.sql`](install.sql)：**完整的最终表结构与必要种子**。不是开发补丁集合，不需要使用者依次修改表结构；不包含生成器表、生成器种子、旧JSON修补或手写Flyway历史。

目标：MySQL 9.7（已在9.7.4验证）、固定Activiti 9.1.0-alpha.98开发基线，不用于生产发布。

## 推荐：由应用完成首次安装

按[从零启动](../docs/new-machine.md)配置独立空库与秘密，然后使用正式 `up/init` 入口。空库由Flyway一次执行完整安装资源：

```text
twinkle-admin/src/main/resources/db/install/B26__twinkle_install.sql
```

它与 `database/install.sql` 内容一致，包含备忘（Memo）结构及菜单，有测试防止两份文件漂移。首次安装建立66张应用/引擎表，Flyway自行建立1张管理表，总计67张；重复启动不会重复安装。`24` 是当前结构版本标识（号段继续 N+1，**不归零**），不是要求使用者执行历史脚本。仓库**只保留最新完整快照** B26≡install；内容含业务功能示例/配置中心/Memo/todo_remind 等终态，并已省略 `sys_user_supplier`、`sys_notice`、死表 `biz_exchange_rate`/`biz_syn_record`、RuoYi 监控菜单 109/111–114 及按钮 1046–1048（保留系统监控父目录与 Job）。**禁止**往 `install.sql` / tip B 尾部打功能补丁；结构演进应新开与最高 V 对齐的完整 `B<N>` 并与本文件同字节。

管理员账号/随机密码由本机配置提供并由应用初始化；SQL不固化人员、密码或密码hash。管理员已存在时不重置。通用申请和业务功能示例流程由显式启用的应用初始化部署；角色审批账号须管理员自行配置，不虚构默认审批人。

## 可选：人工导入同一份完整SQL

仅用于**明确新建的空数据库**，不能用于已有数据库的覆盖、升级或重置。脚本不执行CREATE DATABASE、USE、DROP或已有数据清理。导入前核对实际主机、端口和空库，使用有界数据库账号；密码通过交互提示或受限本地配置提供。

```sh
mysql --host=<目标主机> --port=<目标端口> --user=<安装账号> --password --database=<新空库> --default-character-set=utf8mb4 < database/install.sql
```

Windows PowerShell不支持上面的输入重定向语法时，可在MySQL客户端中对已核对的空库执行 `source database/install.sql`。不要使用 `--force` 忽略错误；MySQL DDL不能整体事务回滚，出现错误应停下检查，不继续覆盖或自动清库。

人工导入后，尚未成为Flyway管理的库。先使用Flyway**官方baseline操作**登记结构版本 **24**，再进入正常应用启动；不要手工插入历史行，也不要全局启用 `baseline-on-migrate`：

```sh
# FLYWAY_URL、FLYWAY_USER、FLYWAY_PASSWORD由受限本地环境注入，不写进命令或Git。
# FLYWAY_LOCATIONS指向本仓库的db/install和db/migration目录。
flyway -baselineVersion=24 -baselineDescription="Twinkle complete installation" baseline
flyway validate
```

这个操作只能用于刚导入本文件且已核对完整性的新库；不能借此接管来源不明的非空库。普通用户优先使用上面的应用自动安装路线，无需另装Flyway CLI。现有CLI会继续拒绝未受管的非空库，不为人工导入旁路安全门禁。

## 只留最新 · 已有库强制 wipe

`db/install` **仅**保留 tip 完整快照（当前 **B26**）；`db/migration` 已按 tip 清空/重基，**仅**保留与 tip 对齐的 `V26` 占位（新鲜安装由 B26 登记为 SQL_BASELINE，不会执行该占位脚本）。历史 B13/B14/B20–B23 与 V1–V23 已从仓库移除；**不提供**旧链升级路径。

**Windows / Mac OrbStack 等已有受管库必须 wipe 后再装**（清掉旧 schema / `flyway_schema_history` / 对应数据卷后，再走空库 `up/init`）。不要期望旧 `flyway_schema_history` 无 wipe 也能升到 tip；也不要同时手工导入完整脚本并重放开发补丁。

结构再变 → 新开 **N+1** 的完整 `B<N>`≡`database/install.sql`，并同步 CLI 最新快照发现逻辑与 install-script 内容 hash 冻结（`max(B)===max(V)`）。不能覆盖或重命名 tip；不能把新结构写回旧号段，也不能用 `IF NOT EXISTS` 或 repair 掩盖问题。没有默认 reset、repair、自动 baseline 或共享库清理操作。

## 验证与许可

安装回归位于admin的显式 `InstallSnapshotIT`，不启动Spring，只有核对实际datadir的独占临时MySQL 9.7实例才能运行。用例覆盖：新空库仅 tip B26 一次安装、重复不重放、人工导入官方 baseline24、classpath 仅 tip。普通单测和常规compatibility-it不会连接这个专用实例；默认完整安装与手工导入使用同一份SQL。

显式运行前，先自行准备本任务新建的独占MySQL9.7数据目录与空闲回环端口，不连接共享开发实例。仅给验证子进程注入以下环境变量，密码不写进命令/Git：

| 变量 | 含义 |
| --- | --- |
| `TWINKLE_INSTALL_SNAPSHOT_OPT_IN` | 明确设置为 `owned-mysql97` |
| `TWINKLE_INSTALL_SNAPSHOT_JDBC` | `jdbc:mysql://127.0.0.1:<动态端口>`，不含账号/密码或数据库路径 |
| `TWINKLE_INSTALL_SNAPSHOT_DATADIR` | 当前工作区 `.twinkle/install-snapshot-verify/mysql-<唯一标识>` 下的新datadir，必须匹配服务器实际值 |
| `TWINKLE_INSTALL_SNAPSHOT_USER/PASSWORD` | 此临时实例的专用凭据，需能创建本测试的合成schema，不复用应用/共享库凭据 |

```sh
mvn -pl twinkle-admin -am verify -Pinstall-snapshot-it -Dtest=CodeGenerationRetirementTest -Dsurefire.failIfNoSpecifiedTests=false
```

用例只新建 `twinkle_install_verify_*` schema，不清库、不repair、不启动应用；验证后正常停止本任务临时mysqld。此profile与现有真实业务兼容性测试分离，缺少显式隔离配置时直接拒绝，不静默跳过。

这不是生产、其他MySQL版本、跨平台或全部业务CRUD验收；没有连接共享验证库。Activiti引擎DDL是Apache-2.0上游派生内容，不伪称原创，详见[第三方说明](THIRD-PARTY-NOTICES.md)及[许可证](licenses/Apache-2.0.txt)。
