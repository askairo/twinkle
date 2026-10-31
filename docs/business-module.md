# 快速接入一个业务模块

目标：在已启动的Twinkle上接入一个有权限、有明确契约、能在现有工作空间使用的新业务，不另造一套管理后台。本指南是 **AI/开发者直接实现的接入路径**；业务生成器、Velocity 模板和配置 UI 已退出运行工程。轻量形状见 [最小 CRUD 参考](examples/minimal-crud.md)，真实分层样例以业务功能示例（`example`）为准，按需裁剪而非整包复制。先完成[新电脑启动](new-machine.md)。

## 1. 先确定最小交付

先列出：模块名/表与字段、生命周期、谁能看/改哪些记录、接口与分页/筛选、是否需要审批/附件/导出。普通CRUD先跑通，再按业务需要接共享能力；不要从带审批的 example 样板整包复制审批、附件和创建幂等。

DTO字段是否可传由具体业务契约决定，`isDel`等不在本指南中被统一禁传/忽略/拒绝；同时保持现有身份、权限和归属校验。状态、长ID、时间与快照字段也按模块明确，不因复制示例悄然改变类型或精度。

## 2. 后端最小结构

通常先放在`twinkle-biz`的独立业务包；只有依赖/复用边界确有需要才增加Maven模块并显式接入父POM与admin依赖。

```text
com.twinkle.<业务名>/
  controller/                  HTTP、校验、响应包装
  appservice/                  事务、权限/归属、跨实体编排
  service/impl/                实体业务规则
  mapper/                      数据访问接口
  domain/
    <Entity>.java              持久化实体
    dto/                       写入/查询请求
    vo/                        明确的展示字段
    assembler/                 纯数据转换
resources/mapper/<业务名>/     对应XML（可选：普通单表若 BaseMapper+lambda 已覆盖查询可暂不建 XML）
```

调用顺序固定`Controller → AppService → Service → Mapper`：Service不接请求DTO；跨模块调用对方公开AppService，不能跨模块直接取Mapper/Service。Entity/DTO/VO转换集中Assembler，不能到处BeanUtils复制；Assembler不做授权、查询或状态推进。

参考`ExampleController`与四个公开 AppService（写 `ExampleAppService`、Query(+export) `ExampleQueryAppService`、Workflow `ExampleWorkflowAppService`、Todo `ExampleTodoAppService`）及`domain/assembler`了解真实分层；**禁止**再拆碎片 `*Policy`/`*Gate`/空壳 Attachment AppService，也**禁止**业务专用审批/作废 API（走通用 `/activiti/workflow`）。不要把全部存量系统控制器都当成已完成规范化的样板。新增/修改显式方法写最小Javadoc，对外字段写Schema，写事务放在合适的应用边界。

## 3. 数据库和种子

- 首次交付使用 `database/install.sql` 的完整结构，应用从对应完整安装资源起步。开发迁移与最终安装分开维护；任务开始时检查最新版本，只新增下一版本，不重写已应用文件/历史checksum。普通业务演练可先只交付新 Flyway；把表/菜单并入 `database/install.sql` 留给安装交付或 Release 前统一对齐。
- 业务表沿现有约定：bigint主键、必要审计/remark、逻辑删除；主从关系、唯一键、历史快照和并发约束按业务设计。
- SQL草案可先放`sql/features/<任务分支>.sql`，正式交付再按评审进入Flyway；不把草案和迁移重复执行。
- 菜单、按钮权限、字典是显式种子；不写真实人员/客户、固定审批账号、密码或密码hash，不自动给普通角色授权。
- 日期筛选包含约定精度、避免对索引列做无必要转换；列表/数量/导出必须用一致的已应用筛选和可见范围。

本指南不新增真实业务表。新库首次启动只执行 tip **B28≡install**，总计 **67** 表（含 Flyway 管理表与 Memo），不建立生成器表；`database/install.sql` 与 tip B 必须同字节。已有受管库 wipe 再装；不靠 repair 或自动接管非空库；开发补丁不代替面向新用户的最终安装脚本。

## 4. HTTP响应与分页

标准响应统一`ApiResult<T>`，无业务载荷为`ApiResult<Void>`；分页为`PageResult<List<RowVO>>`，这里T仍是**完整rows容器**，不是单行类型。

```java
// 普通详情/结果
return ApiResult.success(view);
// 消息不是String数据；无载荷消息使用双参数
return ApiResult.success("保存成功", null);
// 受影响行数映射；正数成功，零/负数失败
return ApiResult.fromRows(affectedRows);
```

列表沿当前控制器模式：

```java
@GetMapping
public PageResult<List<ExampleVO>> list(@Valid ExampleQueryDTO query) {
    startPage();
    return getDataTable(app.list(query));
}
```

上面是待实现模块的方法形状示意，不是仓库已存在的Example业务。保持JSON：普通`code/msg/data`，分页`code/msg/rows/total`；null data省略，分页空数组/long total不丢失。`ApiResult.success("字符串")`表示data，不是自定义msg。新模块不要新增任意Map/Object信封或第三种响应类。

AppService转换分页Entity列表到VO时沿用`PageUtils.toPage`保留PageHelper元数据，再交Controller包装；不能普通stream转换后把总数误当当前页条数。页大小/排序白名单等是业务/API决策，不由此指南统一更改。

## 5. 权限与共享能力按需接入

- 读/写动作先定义如`example:list/query/add/edit/remove`的权限，再配菜单/角色；**权限仅前端操作按钮**（后端方法级`@PreAuthorize`已移除；登录态仍由`SecurityFilterChain`/`authenticated()`保证）。AppService 对跨入口可调用的写操作仍可做归属/程序化校验；不能只靠前端隐藏按钮当作唯一安全边界。
- 审批：继承`AbstractWorkflowService`的业务钩子，推进/驳回/作废走统一入口（通用 `/activiti/workflow`），**禁止**再提供业务专用审批/作废接口；遵守`workflow_role`、`TASK_APPLY_NODE`与申请人身份，不复制另一套审批记录。样板 `workflow_role` label 为 `example_review_role` / `example_approve_role`（tip 空白种子为`admin`）；缺/重/停用仍明确提示，不静默伪造审批人。
- 写接口应挂`@RepeatSubmit`（创建/提交/审批等）；防重沿用现有拦截壳，不全仓扫 POST。
- 样例应演示`@EnableOperateLog`、SysCode `generateCode`（有编号字段时）、`BizTabFetcher` 状态 Tab；只接线既有壳。
- 业务功能示例应演示字段权限双路径：`@JsonFieldPermission`（API 序列化）与 `@FieldPermission` + `@EnableFieldPermission`（Excel 导出）；不重做角色 DataScope；店铺等特殊业务数据权限不做产品。
- 文件：经公开文件AppService，私有桶、上传归属和业务关联授权；使用`OSSService.openObjectStream`并由调用方关闭，不能回退匿名链接。
- 导出：复用`ReportTaskAppService`及私有文件能力，指定列、同范围筛选/权限、本人下载和有界批次；不是当前页导出，也不放宽管理员代查本人任务规则。
- **KEEP（勿当 bug）**：表/列 `biz_example*`、Java 字段如 `bizExampleName`（`@TableField` 映射）、BPMN key `twinkleBizExampleOnboarding`、节点 `task_biz_example_*` 保留历史前缀；包名/HTTP/`example:*` 权限用 example。
- 待办：只有确有正向办理动作时接现有待办扩展，保持本人范围和行动/单据两种去重口径；不要每个列表各轮询一套提醒。

优先阅读[共享能力索引](project.md)、[文件/导出](export-center.md)、[审批](multi-approval.md)、[工作台](workbench.md)，不把“可复用”误解成忽略各自安全边界。

## 6. 前端接入点

在同级`twinkle-vue`中按模块分开：`src/api/<模块>.ts`负责明确接口模型，`src/features/<模块>/`放业务组件/状态，`src/views/`放页面。参考`src/api/examples.ts`使用现有request，读取完整信封，不自动解包/摊平；沿用该客户端的分页row类型约定，不把后端完整容器泛型生搬进前端造成嵌套数组。

接入顺序：

1. 明确API/VO与输入模型，长ID沿模块已约定的字符串策略传递，不转Number丢精度；不全局改既有序列化。
2. 在`src/router.ts`注册本地可信组件的懒加载路由；不要执行服务端传来的任意组件路径。
3. 在`src/features/workspace/model.ts`的静态菜单表注册路径/标题/icon/权限；再配置服务端菜单和角色权限。菜单/路由不是只改数据库就自动生成页面。前端 `icon` 必须是 `WorkspaceLayout.vue` 内 `icons` 白名单键（如 `book`/`briefcase`）；未知键会得到空图标。
4. 用`PageHeader`、`PaginationBar`、`DrawerPanel`及共享ui.css；保留全宽紧凑布局、亮暗/手机/减少动画。
5. 通过workspace上下文和现有导航方法接入，保持总计8个标签（含固定首页）、FIFO、脏/忙保护、后台不抢前台；不在模块里另造标签容器。
6. 详情/编辑若使用路由抽屉，沿样板保留背景列表的已应用筛选、分页、滚动，不以打开详情重查全部列表。

## 7. 最小验收清单

- [ ] 明确Entity/请求/VO、独立Assembler、事务/权限与API Schema；无跨模块Mapper直调。
- [ ] 专用隔离库迁移可重复；旧迁移和已有数据保留。
- [ ] 非授权/非归属拒绝，普通账号与管理员按业务验证，不只测root成功。
- [ ] 空列表、大总数、筛选/分页转换、详情及错误JSON契约，字段白名单按本业务而非统一禁传策略。
- [ ] 前端路由/菜单/按钮权限、实际请求、抽屉/标签保护、手机与无障碍；没有mock伪装业务成功。
- [ ] 按风险做窄单测，再做明确授权的真实CRUD/可选审批/文件闭环；通用`check`只证明启动/读取，不代替业务验收。
- [ ] 代码、运行文档及任务证据一致；不提交本机配置/临时账号/文件，Git/部署另授权。

## 8. 不再维护业务生成模板

新增业务直接遵循本指南、`AGENTS.md`、最小 CRUD 形状及已验收真实模块，不恢复 `.vm`、生成 API、配置 UI 或模板兼容壳。审批、附件、导出均按明确需求接入，不因参考 example 样板就自动增加。

`create`仅用于派生整个后端工程，不是业务生成器；它仍须先audit，不复制私有配置、缓存、旧模板或Git。新派生工程须独立验证，不能继承本体的验收结论。
