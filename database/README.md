# Twinkle 完整安装脚本

面向首次使用者的交付文件是 [`install.sql`](install.sql)：**完整的最终表结构与必要种子**。不是开发补丁集合，不需要使用者依次修改表结构；不包含生成器表、生成器种子、旧JSON修补或手写Flyway历史。

目标：MySQL 9.7（已在9.7.4验证）、固定Activiti 9.1.0-alpha.98开发基线，不用于生产发布。

## 推荐：由应用完成首次安装

按[从零启动](../docs/new-machine.md)配置独立空库与秘密，然后使用正式 `up/init` 入口。空库由Flyway一次执行完整安装资源：

```text
twinkle-admin/src/main/resources/db/install/B24__twinkle_install.sql
```

它与 `database/install.sql` 内容一致，包含备忘（Memo）结构及菜单，有测试防止两份文件漂移。首次安装建立66张应用/引擎表，Flyway自行建立1张管理表，总计67张；重复启动不会重复安装。`24` 是当前结构版本标识，不是要求使用者执行前23份脚本。内容对齐 V24 终态（相对 V23 省略 RuoYi 监控菜单 109/111–114 及按钮 1046–1048，保留系统监控父目录与 Job；相对 V22 已省略死表 `biz_exchange_rate`/`biz_syn_record`；相对 V21 已省略 `sys_notice` 及通知菜单/字典；相对 V20 已省略 `sys_user_supplier`；业务功能示例/配置中心/Memo/todo_remind 等保留），不是在旧 B 尾部追加补丁。**禁止**文档或实践再往 `install.sql` / 旧 B 尾部打功能补丁；结构演进应新开与最高 V 对齐的完整 `B<N>` 并与本文件同字节。

管理员账号/随机密码由本机配置提供并由应用初始化；SQL不固化人员、密码或密码hash。管理员已存在时不重置。通用申请和业务功能示例流程由显式启用的应用初始化部署；角色审批账号须管理员自行配置，不虚构默认审批人。

## 可选：人工导入同一份完整SQL

仅用于**明确新建的空数据库**，不能用于已有数据库的覆盖、升级或重置。脚本不执行CREATE DATABASE、USE、DROP或已有数据清理。导入前核对实际主机、端口和空库，使用有界数据库账号；密码通过交互提示或受限本地配置提供。

```sh
mysql --host=<目标主机> --port=<目标端口> --user=<安装账号> --password --database=<新空库> --default-character-set=utf8mb4 < database/install.sql
```

Windows PowerShell不支持上面的输入重定向语法时，可在MySQL客户端中对已核对的空库执行 `source database/install.sql`。不要使用 `--force` 忽略错误；MySQL DDL不能整体事务回滚，出现错误应停下检查，不继续覆盖或自动清库。

人工导入后，尚未成为Flyway管理的库。先使用Flyway**官方baseline操作**登记结构版本22，再进入正常应用启动；不要手工插入历史行，也不要全局启用 `baseline-on-migrate`：

```sh
# FLYWAY_URL、FLYWAY_USER、FLYWAY_PASSWORD由受限本地环境注入，不写进命令或Git。
# FLYWAY_LOCATIONS指向本仓库的db/install和db/migration目录。
flyway -baselineVersion=22 -baselineDescription="Twinkle complete installation" baseline
flyway validate
```

这个操作只能用于刚导入本文件且已核对完整性的新库；不能借此接管来源不明的非空库。普通用户优先使用上面的应用自动安装路线，无需另装Flyway CLI。现有CLI会继续拒绝未受管的非空库，不为人工导入旁路安全门禁。

## 开发历史与对外安装分开

`db/migration` 保留已应用迁移的原文件与checksum，供维护原有开发库。新库由完整安装资源起步，已有受管库不会执行完整安装去覆盖数据。不要把开发历史当成首次安装教程，也不要同时手工导入完整脚本并重放开发补丁。

将来升级结构时，最终安装脚本继续表达当时的完整状态，并用与所含最高迁移版本对应的新 `B<版本>` 资源承接。已执行的旧完整快照也须冻结原内容；当前Flyway的baseline校验不会自动拦截快照改写，不能替代文件hash回归。演进时新开与当时最高 V 对齐的 `B<N>` 后，须同步更新 CLI 最新快照发现逻辑与 install-script 测试（含新快照内容 hash 冻结；旧 B 保留既有固定 hash）。不能覆盖或重命名；冻结快照含 `B13__twinkle_install.sql` / `B14__twinkle_install.sql` / `B20__twinkle_install.sql` / `B21__twinkle_install.sql` / `B22__twinkle_install.sql` / `B23__twinkle_install.sql` 及 V1—V23 原文件。新空库只执行B24；旧B23库通过V24升级，旧B22库通过V23—V24升级，旧B21库通过V22—V24升级，旧B20库通过V21—V24升级，旧B14库通过V15—V24升级，旧B13或V1—V13库通过V14—V24升级，已完成V24的库不重放快照。不能把新结构写回旧B，再让迁移重复建表，也不能用 `IF NOT EXISTS` 或repair掩盖问题。没有默认reset、repair、自动baseline或共享库清理操作。

## 验证与许可

安装回归位于admin的显式 `InstallSnapshotIT`，不启动Spring，只有核对实际datadir的独占临时MySQL 9.7实例才能运行。7项真实MySQL/Flyway用例覆盖错误B13重放复现、baseline校验不拦截快照改写的实际行为、新空库仅B24、旧B14/V13升级、已完成V24不覆盖、结构/种子等价、人工导入官方baseline24及重复执行。普通单测和常规compatibility-it不会连接这个专用实例；默认完整安装与手工导入使用同一份SQL。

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
