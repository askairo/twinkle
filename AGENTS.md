# Twinkle — Agent 开发规范

Twinkle 是 Java 25 / Spring Boot 4.0.7 的通用后端脚手架，不是行业 ERP。固定 Activiti 9.1.0-alpha.98 为开发基线，不用于生产发布。项目介绍和共享能力见 `docs/project.md`。本文优先于其他 Agent 文件。

## 架构

`Controller -> AppService -> Service -> Mapper`。

- Controller 只调用 AppService；AppService 负责编排、权限、跨实体校验和事务。
- 同模块 AppService 调用 Service；跨模块经对方公开 AppService，禁止环依赖和跨模块直调 Mapper/Service。
- Service 接收 Entity，不接收 DTO，不反向调用 AppService。
- DTO/QueryDTO/ImportDTO 只在 Controller、AppService、Assembler 边界使用。
- 全部 Entity/DTO/VO、集合/Map 等纯数据结构转换归入 `domain/assembler/XxxAssembler`；业务规则不能塞进 Assembler。
- 禁止在业务层使用 BeanUtils/BeanUtil.copyProperties 或散落手写映射。
- 包结构：`com.twinkle.<module>/{controller,appservice,service/impl,mapper,domain/{dto,vo,assembler},config}`。
- 普通单表 Mapper 可只继承 `BaseMapper` 并用 Service `lambdaQuery`；复杂 SQL 再补 `resources/mapper/<module>/` XML。 增量业务先加下一版 Flyway；`database/install.sql` 在安装交付前再对齐。

## AI 接入与样例

- 业务代码由 AI/开发者依据本规范与 `docs/business-module.md` 实现；不恢复 Generator、Velocity/.vm、生成 API 或配置 UI，也不维护另一套模板规范。
- 真实样例按需阅读：业务功能示例的 Controller/Assembler/Entity Service 与前端共享列表/抽屉；最小 CRUD 形状见 `docs/examples/minimal-crud.md`。样例不是整包复制许可，普通 CRUD 不引入审批、附件、导出、幂等或额外 Maven 模块。
- **带审批样板目标形状（example）**：公开 AppService 仅约 4 个——写（`ExampleAppService`）、Query(+export)（`ExampleQueryAppService`）、Workflow/审批前后（`ExampleWorkflowAppService`）、Todo（`ExampleTodoAppService`）。禁止再拆碎片 `*Policy` / `*Gate` / 空壳 `*AttachmentAppService`；审批推进/驳回/作废只走通用 `/activiti/workflow`，禁止业务专用审批/作废 API。表/列 `biz_example*` 与流程 key `twinkleBizExampleOnboarding`（节点 `task_biz_example_*`）保留历史前缀；包/HTTP/权限用 `example`。
- 开始实现前明确字段、写入契约、可见范围和权限；只有明确需要时接共享能力。不得凭样例虚构已部署流程、审批账号、角色授权或业务状态。
- 新接口必须具名 DTO/VO、完整响应泛型，分页转换保留 PageHelper total；AppService 对跨入口可调用的业务操作仍校验权限/归属。前端静态注册且复用共享 request、列表/分页/抽屉与工作区脏忙保护。
- 新模块不得依赖模板替换后的“编译通过”自证业务正确；按改动验证真实调用路径、拒绝路径和事务边界。只改文档/退役入口不要求另造业务接入项目。

## 编码与数据

- 一个方法只负责业务规则或流程编排；复杂方法拆分，不新增无需求的抽象、依赖或兼容层。
- 所有新增/修改的显式方法补最小 Javadoc，含参数语义；有返回值时包含 `@return`。
- DTO 本地校验；AppService 做数据库、权限、跨行、远程校验。错误指出对象、当前情况和可行动作。
- 写操作必须有事务；跨实体事务在 AppService；查询优先只读事务。
- Entity/DTO/VO 对外字段补 OpenAPI 说明。状态用语义化字符串；前端可见枚举同步字典。
- 主键 bigint；逻辑删除 `is_del`；业务表主从表均包含 BaseEntity 的审计、remark 和逻辑删除列。
- 引用数据保留 ID + 必要历史快照；不随基础资料更名改写历史。
- 列表时间范围包含时分秒，注意可索引的边界比较；多选用 List，批量主键用 ids；明细筛选优先 exists。
- BaseController 统一分页；Controller 不手动调用 PageHelper.startPage。

## 共享能力与流程

优先复用 `docs/project.md` 中的现有能力，不再造工具。

- 异步：即时/聚合使用ContextAwareAsyncExecutor，延迟日志使用DelayedAsyncExecutor。不得跨线程泄漏用户上下文，不保留弃用兼容类或在新代码中引入旧入口。
- Excel模型必须显式列白名单（ExcelProperty + ExcelIgnoreUnannotated），不可把JSON隐藏字段当Excel保护。报表复用ReportTaskAppService；启动时将残留WAITING/RUNNING收成FAIL且不自动重试；MinIO导出用通用分页临时文件上传，不调用阿里专属分片。跨模块文件传输经FileTransferAppService，报表任务与文件入口都检查归属，签名按需短期生成，不记录或持久化。容器内 MinIO put/get 用 `TWINKLE_MINIO_ENDPOINT`；签发下载链接用 `TWINKLE_MINIO_PUBLIC_ENDPOINT`（空则回退 endpoint），禁止对已签名 URL 改写 host；自定义 region 设 `TWINKLE_MINIO_REGION`。
- 对象流使用OSSService.openObjectStream，由调用方关闭；提供者不得在读取结束前关闭客户端。弃用入口必须迁移调用/测试/文档后删除，不能只去掉注解。
- 审批业务继承 AbstractWorkflowService，只实现业务钩子；推进、驳回、作废走通用审批入口（`/activiti/workflow`），禁止业务模块再暴露专用审批/作废 HTTP。
- 写接口（创建/提交/审批推进等幂等性差的 POST/PUT/DELETE）应挂 `@RepeatSubmit`；沿用现有短窗同用户同接口壳，不另造防重框架，也不给查询接口误标。
- 样例（Memo / 业务功能示例 / 流程示例）应演示既有壳接线：写路径挂 `@EnableOperateLog`、有编号字段时走 SysCode `generateCode`、列表状态 Tab 走 `BizTabFetcher`；只接线不重做框架。
- 业务功能示例应演示字段权限双路径：接口返参用 `@JsonFieldPermission`（序列化），Excel 导出用 `@FieldPermission` + `@EnableFieldPermission`（注解切面）；只接线不重做框架，不重做角色 DataScope、不做店铺特殊 DataScope 产品。
- 跳过节点通过 BPMN skipExpression 和流程变量，不用业务状态模拟。
- 驳回尊重 toTaskDefinitionKey；不传则回上一历史节点。显式目标必须属于当前实例已执行历史。
- BPMN 标识与 ProcessConstants 一致，含可展示的 DI；不支持任意前向跳转。
- 流程状态与业务状态分离，不重复维护审批记录。

## 安全、品牌与初始化

- 统一 Twinkle 品牌，禁止公司名称、内部域名、私有 IP、真实人员/客户/业务数据进入模板。
- 保留第三方许可证及必要版权声明，不伪造原创归属。
- 配置从环境变量/被忽略的本地文件注入；不提交密码、Token、云密钥，不在日志中打印它们。
- 本地存储默认可用；云存储可选，未配置不能阻断基础启动。
- 工具链检查必须核对实际 Java/javac/Maven JVM；只在子进程对齐项目 JDK25，不改系统环境。开发数据库为 MySQL9.7，不能覆盖旧3306或复用旧版本Docker卷。
- 不重命名或编辑 tip 已交付的完整安装快照与对齐的 V 占位；结构再变开 **N+1** 完整 B≡install（号段不归零），不用 IF NOT EXISTS 或 repair 掩盖重放。原生 JSON 历史值可读是独立门禁，不能由普通审批接口成功代替。
- 对外首次安装交付完整定稿的 `database/install.sql`，与 `db/install` tip **B27** 同字节；新空库只执行完整安装。**已有受管库须 wipe 再装**；禁往 install/tip B 尾部打补丁；禁业务 V* 叠旧。验证同一份 SQL、新隔离空库与重复运行，不从本机业务数据 dump 交付。
- 初始化不得覆盖已有配置或删除数据库；重置必须单独明确授权。
- 新项目生成不复制 .git、缓存、日志、node_modules、target、本地配置和历史业务 SQL。

## 日志、SQL 与验证

- 日志：`[业务标识] 描述, key={}`；批量记录成功失败数；异常带上下文而不带秘密。
- SQL 任务暂存在 `sql/features/{branch}.sql`；正式初始化基线与增量迁移分离，不扫描历史公司补丁。
- 单测不启动 Spring、不连接真实服务；容器/集成测试位于 admin，使用明确隔离环境。
- DoD：行为、分层、命名、Javadoc、事务和权限正确；检查全部调用方；清理死代码；执行与改动相匹配的验证并记录未验证项。
- 禁止用跳过测试的构建声明完整验收通过。

## 工作区

保留用户已有修改；不修改来源项目。项目管理文档放在外部 Obsidian，不混入运行文档。分支使用 feat-/fix-/task-/perf-；未明确授权不提交或推送。

## 代码格式

开发为主；提交前本地跑通门禁。CR 不靠手改缩进。

| 用途 | 命令 |
| --- | --- |
| 开发 apply | `mvn -q spotless:apply`（仓库根） |
| 门禁 check | `mvn -q spotless:check` |

- 工具：**Spotless** + **google-java-format**（GOOGLE style；版本钉在根 `pom.xml`）。
- IDE：IntelliJ / VS Code 启用 **google-java-format** 与 **format on save**；与 `spotless:apply` 对齐，避免混用其它缩进风格。
- 可选 pre-commit：可本地挂 `spotless:check`；跳过方式随所用钩子文档，**非**仓库强制。
- **CR mustFix**：`mvn -q spotless:check` 失败即打回。

