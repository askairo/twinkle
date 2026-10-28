# Twinkle 完整安装脚本

面向首次使用者的交付文件是 [`install.sql`](install.sql)：**完整的最终表结构与必要种子**。不是开发补丁集合，不需要使用者依次修改表结构；不包含生成器表、生成器种子、旧JSON修补或手写Flyway历史。

目标：MySQL 9.7（已在9.7.4验证）、固定Activiti 9.1.0-alpha.98开发基线，不用于生产发布。

## 推荐：由应用完成首次安装

按[从零启动](../docs/new-machine.md)配置独立空库与秘密，然后使用正式 `up/init` 入口。空库由Flyway一次执行完整安装资源：

```text
twinkle-admin/src/main/resources/db/install/B13__twinkle_install.sql
```

它与 `database/install.sql` 内容一致，有测试防止两份文件漂移。首次安装建立66张应用/引擎表，Flyway自行建立1张管理表，总计67张；重复启动不会重复安装。`13` 是当前结构版本标识，不是要求使用者执行前12份脚本。

管理员账号/随机密码由本机配置提供并由应用初始化；SQL不固化人员、密码或密码hash。管理员已存在时不重置。通用申请和供应商流程由显式启用的应用初始化部署；角色审批账号须管理员自行配置，不虚构默认审批人。

## 可选：人工导入同一份完整SQL

仅用于**明确新建的空数据库**，不能用于已有数据库的覆盖、升级或重置。脚本不执行CREATE DATABASE、USE、DROP或已有数据清理。导入前核对实际主机、端口和空库，使用有界数据库账号；密码通过交互提示或受限本地配置提供。

```sh
mysql --host=<目标主机> --port=<目标端口> --user=<安装账号> --password --database=<新空库> --default-character-set=utf8mb4 < database/install.sql
```

Windows PowerShell不支持上面的输入重定向语法时，可在MySQL客户端中对已核对的空库执行 `source database/install.sql`。不要使用 `--force` 忽略错误；MySQL DDL不能整体事务回滚，出现错误应停下检查，不继续覆盖或自动清库。

人工导入后，尚未成为Flyway管理的库。先使用Flyway**官方baseline操作**登记结构版本13，再进入正常应用启动；不要手工插入历史行，也不要全局启用 `baseline-on-migrate`：

```sh
# FLYWAY_URL、FLYWAY_USER、FLYWAY_PASSWORD由受限本地环境注入，不写进命令或Git。
# FLYWAY_LOCATIONS指向本仓库的db/install和db/migration目录。
flyway -baselineVersion=13 -baselineDescription="Twinkle complete installation" baseline
flyway validate
```

这个操作只能用于刚导入本文件且已核对完整性的新库；不能借此接管来源不明的非空库。普通用户优先使用上面的应用自动安装路线，无需另装Flyway CLI。现有CLI会继续拒绝未受管的非空库，不为人工导入旁路安全门禁。

## 开发历史与对外安装分开

`db/migration` 保留已应用迁移的原文件与checksum，供维护原有开发库。新库由完整安装资源起步，已有受管库不会执行完整安装去覆盖数据。不要把开发历史当成首次安装教程，也不要同时手工导入完整脚本并重放开发补丁。

将来升级结构时，最终安装脚本继续表达当时的完整状态；已应用文件不改，已有环境的迁移单独管理。没有默认reset、repair、自动baseline或共享库清理操作。

## 验证与许可

本轮在全新本机隔离MySQL 9.7.4实例中执行了这份完整SQL，逐项对照最终结构：66张表、1051个字段、171条索引列记录、40个外键及种子一致。实际Flyway验证了空库一次完整安装、重复启动无新增迁移、已有开发库不被完整脚本覆盖，以及人工导入后的官方baseline接管。

这不是生产、其他MySQL版本、跨平台或全部业务CRUD验收；没有连接共享验证库。Activiti引擎DDL是Apache-2.0上游派生内容，不伪称原创，详见[第三方说明](THIRD-PARTY-NOTICES.md)及[许可证](licenses/Apache-2.0.txt)。
