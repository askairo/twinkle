# Twinkle 架构与共享能力

**Build something bright.** Java25 / Spring Boot4.0.7 / 固定Activiti9.1.0-alpha.98开发基线，独立配套Twinkle Vue；不用于生产发布。编码约定见AGENTS.md，初始化见initialization.md，矩阵见development-baseline.md。

## 开始使用与扩展

新电脑请按[从零启动](new-machine.md)配置独立开发环境，再用正式`check`检查实际运行目标；新模块按[业务接入](business-module.md)串联分层、迁移、权限、前端静态路由/标签和共享能力，不另造基础设施。文档/脚本单测不等于空机、Docker或生产认证，默认check不登录，带身份验证须显式选择。

## 模块

| 模块 | 职责 |
|---|---|
| twinkle-admin | 启动、HTTP、环境、Flyway、首次管理员/流程、存储健康 |
| twinkle-framework | JWT、无状态 Spring Security、方法权限、数据源、缓存、Web |
| twinkle-system | 人员、组织、岗位、角色、菜单、字典、配置、文件元数据 |
| twinkle-common | 通用模型、异常、上下文并发、文件/Excel 基础工具；共享 HTTP 工具类型（不含 OkHttp Spring 装配） |
| twinkle-starter / twinkle-starter-autoconfigure | 平台聚合 starter；含 OkHttp HTTP 客户端装配（原独立 `twinkle-http-client*` 已退役） |
| twinkle-activiti | 统一审批、授权、历史目标筛选、流程定义管理 |
| twinkle-quartz | 任务定义、执行与日志（内存调度器） |
| twinkle-mcp | Spring AI MCP Server：目录只读查询与待办统计（无消息发送） |
| twinkle-biz | 通用申请示例、共享附件/导入导出/工作台扩展 |

通用申请示例位于 `com.twinkle.demo`；业务功能示例为独立业务样板。新示例按 Controller -> AppService -> Service -> Mapper、DTO/Assembler/VO 落地。存量系统控制器仍需逐步统一，不能把规范文件更新当成全仓架构验收。

## AI 业务接入

业务生成器、生成API/配置UI与Velocity模板已退役，不属于运行工程。新增业务直接遵循[业务接入](business-module.md)、[最小CRUD形状](examples/minimal-crud.md)及AGENTS.md，以已验收业务功能示例模块为真实分层/共享UI样例，按需裁剪，不整包复制审批、附件、导出。整项目派生CLI仍保留，与业务生成器不同。

## API响应

标准信封使用明确泛型的ApiResult<T>，无载荷Void；旧HashMap型AjaxResult、重复R和toAjaxNew已从源码退役。特殊接口由具名响应类型保持字段位置，前端不自动解包；String成功数据与消息不再共享单参重载。协议、保留的历史行为与本地验证边界见[API响应契约](api-responses.md)。这不代表运行预览已替换或存量控制器分层全部整改。

## 个人行动工作台与全局提醒

两个业务的本人正数行动清单，首页/全局提醒共用摘要，进入带personParam与动作的原业务列表；引擎公开当前活动事实窗口、业务公开批量可见性、按动作单据去重计数。三视图历史扫描不再作为首页，真实历史不删除。不是跨模块私表JOIN或新索引同步系统。API/授权/性能边界见[workbench.md](workbench.md)，原审批执行和旧统计契约不替换。

## 通用申请

- `ApplicationDTO` 只接收可编辑内容，不能注入身份/业务状态。
- 申请人可编辑草稿/退回申请；已启动流程不允许改审批人和跳过规则。
- 流程变量由服务器生成，审批请求不能改写示例的跳过规则或审批人。
- `AbstractWorkflowService` 只调用业务状态钩子；推进由统一引擎完成。
- 通用审批保留workflow_role字典角色→账号配置，启动与推进前刷新角色变量，再与受校验业务值融合；不要求每个业务硬编码审批账号。申请首节点按ProcessConstants.TASK_APPLY_NODE识别，显示名称不参与判断，前后端模板均做契约测试。
- `WorkflowEntryAppService` 在钩子之前验证当前办理人和驳回目标；历史/进度验证参与人可见范围。
- 不传目标时回最近已办理节点；显式目标只允许当前实例已完成的前置节点，拒绝当前/未来/未执行节点。
- 进度读取依据实际历史和节点顺序，不在查询时重新执行任意 BPMN 表达式；跳过显示为独立状态。
- 顺序流程保持兼容；新增有界并行会审（全员通过）/或审（任一通过），整轮驳回/取消/新轮、taskId和流程行事务锁、每人历史和权限。更多并行网关/串行多实例/加减签并未认证，完整规则和验证入口见multi-approval.md。

BPMN `processes/twinkle-application.bpmn20.xml` 与单人 key 保持；多人另用 `twinkle-application-multi.bpmn20.xml` / `twinkleApplicationMulti`，名单由业务服务生成。多审批人字段与摘要容量已在 tip 完整安装中；不重复建投票记录表。

## 业务功能示例业务样板


侧栏 **示例**组（`examples-group`）下挂含流程业务功能示例与无流程备忘；已去掉一级「协作」。表 `biz_memo` / `biz_example*` 与 Memo 包保留。

独立 `com.twinkle.example` 模块：主从资料/联系人、公共资质关联与两级 `twinkleBizExampleOnboarding` 定义，仍继承 AbstractWorkflowService。公开 AppService **仅四件**：写 `ExampleAppService`、Query(+export) `ExampleQueryAppService`、Workflow/审批前后 `ExampleWorkflowAppService`、Todo `ExampleTodoAppService`；禁止碎片 Policy/Gate/空壳 Attachment AppService；审批推进/驳回/作废只走通用 `/activiti/workflow`，无业务专用审批/作废 API。编号经公开 `CodeReferenceAppService.generate`。**KEEP**：表/列 `biz_example*`、节点 `task_biz_example_*`、流程 key `twinkleBizExampleOnboarding`。业务读策略仅注册业务功能示例；通用 HTTP 默认不接受任意流程变量；共享读取不开放历史补写或作废。参与者权限、上一历史节点驳回及 all/any 保留。细节与配置见 [example-onboarding.md](example-onboarding.md)。相关结构已纳入 tip **B28≡install**；已有库须 wipe 再装。

## 本人导出中心

业务功能示例列表复用 ReportTaskAppService 异步导出已应用筛选下的全部可见主记录，Excel白名单/文本ID/最多10万条，无当前页截断；结果经分页临时文件和公开FileTransferAppService上传私有MinIO。导出中心仅本人，状态/失败/真实分页、授权60秒链接及普通文件入口均做归属限制（含管理员），不改已应用迁移或角色授权。接口和重启/配额/签名持有者边界见[导出中心](export-center.md)。

## 权限与存储

- 登录、验证码、受控健康和开发 API 文档可公开；文件、流程及管理 API 默认认证。
- 方法权限生效；人员修改不接受普通资料接口改写密码；密码/历史密码不序列化回前端。
- 流程定义管理需 `activiti:definition:manage`，底层引擎接口需 `activiti:engine:manage`，不能让普通账号绕过通用审批入口。
- 受保护业务文件的requireAccess约束先于管理员/上传者兜底执行，报表归属不能通过普通文件接口旁路。
- MinIO 私有桶仅创建缺失桶，不改已有桶策略。文件标识有数据库元数据；本人/管理员或已注册业务策略授权可读，签名链接短期有效。业务只读状态和资格关系不得由旧通用附件HTTP绕过；绑定新资格仍要求上传归属，不把共享读取当成所有权。
- 前端默认不执行服务端任意组件路径；只注册已实现页面，界面权限不能替代后端校验。
- 远程 URL 导入默认禁用；阿里专属预览和旧分片功能不伪装成 MinIO 能力。

## 共享能力索引

- ContextAwareAsyncExecutor：即时/聚合任务的SecurityContext、RequestContext、TTL传播；DelayedAsyncExecutor：延迟日志调度，应用退出由ShutdownManager正常关闭。旧兼容壳已移除。
- OSSService.openObjectStream：统一对象流所有权，调用方关闭；MinIO共享客户端保持可用，阿里每次读取创建的客户端随流关闭释放，不在读取前提前关闭。
- EasyExcelUtil / EasyExcelAppService / ImportAppService / ReportTaskAppService：导入导出与结果跟踪（仅 EasyExcel；已移除旧 POI ExcelUtil/@Excel）。
- CodeReferenceAppService.generate：跨模块公开的业务编码入口；底层ISysCodeService不供跨模块直调。
- CommonAttachmentQueryAppService：bizModel + bizId 关联附件。
- TodoCountFetcher / BizTabFetcher：待办扩展与状态计数。没有业务 fetcher 时空工作台也能启动。
- twinkle-mcp：默认关闭的Spring AI MCP Server（`/mcp`，STREAMABLE/SYNC）。工具：`search_erp_users` / `list_erp_departments` / `list_erp_roles` / `get_todo_counts`；JWT/本人范围/目录权限与会话归属保护，不发送消息。启用模式真实协议仍未验收，见[mcp.md](mcp.md)。
- Excel字段白名单、字典双向转换、资源所有权与代表模板边界见[excel.md](excel.md)。

通用能力存在不代表所有旧工具接口都已做端到端验收。验证码开关、空字典、默认存储、密码策略等启动和联调发现的问题已补充验证。

## 审批与表单（当前方案）

审批与业务表单采用三件套：BPMN 流程设计器、独立业务表单/业务表、统一审批入口（`WorkflowEntryAppService`）。业务模块自建表单与状态机，流程变量与办理人由服务端按会话与模型绑定生成；HTTP 审批入口使用 `ApprovalInfo2DTO`，请求体不含可伪造的申请人/审批人身份字段，身份一律取当前登录会话。

本地文件下载走 `FileUtils.writeBytes(filePath, OutputStream)`（显式路径）；对象写入走 OSS/`FileStorageAppService` 授权路径，不提供按 uploadDir 自动拼 UUID 的本地写盘重载。

## 验证与边界

已做Windows/JDK25/MySQL9.7本地核心HTTP/Chrome、真实事务/权限/审批/MinIO、重复初始化及旧8在途/JSON历史迁移专项验证。当前改动必须重新跑相应测试；不沿用旧Java17/MySQL5.7阶段结果作为新基线证明。

Spring cache 采用版本化 Jackson3 协议及按 reader Bean 的资源隔离；RedisTemplate 会话/配置不统一改键。详见 development-baseline.md。

不自动安装系统服务或修改远程机器。生产、5.7数据搬迁、SQL/实体全面审计、旧Git历史与第三方许可、所有存量接口、完整派生成对工程和跨平台验收仍单独完成；不把项目生成器的包名/模块重写通过当成全部派生业务验收通过。
