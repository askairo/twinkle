# 最小 CRUD 形状参考

这是供 AI/开发者阅读的短约定，不是生成模板、已部署业务或可直接粘贴的完整模块。真实分层依据 `twinkle-biz/src/main/java/com/twinkle/supplier/`，前端依据配套仓库 `src/api/examples.ts`、`src/views/ExamplesView.vue` 和共享抽屉组件。先读 [业务接入](../business-module.md) 与根 `AGENTS.md`；冲突以规范为准。

产品菜单：备忘挂在**示例**组（`examples-group`）下，与含流程的业务功能示例并列；**无**一级「协作」专区，memo **不**挂审批流程。

## 普通单表只保留这些

以“备忘条目”为形状说明：主键 `id`、业务字段 `title`，以及 BaseEntity 的审计、`remark`、`is_del`。名称仅用于说明，不创建表、菜单、路由或运行 Bean。

| 层 | 最小职责 / 方法形状 |
| --- | --- |
| Entity | `Memo extends BaseEntity`；Long 主键、业务字段及 Schema；不要重复声明继承审计列 |
| DTO | `MemoDTO(title, remark)`，本地必填/长度校验；本业务不接受身份字段 |
| QueryDTO | 明确的筛选字段；时间范围带时分秒；不接自由 SQL/排序表达式 |
| VO | 明确展示字段；Long 主键按所选 API 契约无损输出，不经前端 Number |
| Assembler | `create(dto)`、`update(id, dto)`、`criteria(query)`、`view(entity)`、`views(rows)`；只做纯转换，分页用 `PageUtils.toPage` |
| Controller | 调用 AppService；校验 DTO、方法权限、日志与响应包装；列表使用 BaseController 分页入口 |
| AppService | `list(query)`、`detail(id)`、`create(dto)`、`update(id,dto)`、`remove(id)`；权限/归属、存在性、事务、审计及更新行数检查 |
| Service/Impl | 接收 Entity / 主键，不接 DTO、VO；只负责实体规则和本模块 Mapper 调用 |
| Mapper/XML | 明确查询列及绑定参数；逻辑删除与筛选范围一致；不接受自由 SQL。普通单表可用 `BaseMapper` + Service `lambdaQuery()`/`QueryWrapper`，**不强制**为本表新建 Mapper XML；复杂 SQL、多表或需显式列清单时再补 `resources/mapper/<业务名>/` |

## 一条请求应当怎样经过各层

```text
GET list(query)
  Controller: startPage() -> app.list(query) -> getDataTable(rows)
  AppService: 权限/可见范围 -> Assembler.criteria(query)
              -> service.list(criteria) -> Assembler.views(entityRows)
  Service: Mapper.list(entityCriteria)
  Assembler.views: PageUtils.toPage(entityRows, convertedVOs)
  返回: PageResult<List<MemoVO>>，保留完整total

POST create(dto)
  Controller: @Valid + add权限 -> app.create(dto)
  AppService: 写事务 + add权限 -> Assembler.create(dto)
              -> 服务器会话审计/业务校验 -> service.create(entity)
              -> 检查结果/主键 -> 返回主键
  返回: ApiResult<String>（本例约定字符串ID）

PUT update(id,dto) / DELETE remove(id)
  AppService: 写事务 -> 权限/归属 -> 读取或按需求加锁
              -> 存在性/可编辑状态 -> Assembler转换 -> Service写入
              -> 影响行数必须符合预期，不以0行假报成功
  返回: ApiResult<Void>
```

AppService 不把 DTO 传给 Service；Controller 不越过 AppService；实体/DTO/VO/集合转换不散落在业务方法。不新增无需求的抽象基类、通用 CRUD 框架或 BeanUtils 映射。此例 DTO 的输入白名单是本例选择，不是全局禁止其他业务接收 `isDel` 的政策。

## 前端最小形状

```text
src/api/memos.ts               明确Input/Row/Query，复用request，读取完整信封
src/views/MemosView.vue        PageHeader + 列表/分页 + DrawerPanel编辑
src/router.ts                 本地可信组件懒加载静态注册
src/features/workspace/model.ts 静态菜单、标题和权限
```

- loading / empty / error / unauthorized 分开；不以错误或未知状态假装空列表。
- 搜索应用后回第一页；保留筛选、分页和工作区缓存。保存期间禁改字段、禁重复提交。
- 注册 `useWorkspaceState` 的 dirty/busy，使用工作区 leave/router 方法，不另造标签容器。
- 请求迟到不得污染新身份、已关闭抽屉或已卸载页面；关闭/卸载使对应代次失效。
- 只新增本业务需要的 list/query/add/edit/remove 权限；菜单和角色必须显式配置，不自动给普通账号授权。

## 真实样例如何裁剪

从业务功能示例（example）只取分层与权限/映射/共享 UI 的用法。**普通 CRUD 不复制**联系人主从、资质附件、编号规则、审批读策略/业务钩子、报表、创建幂等、工作台提醒等特有流程。确需审批时再读当前公开审批入口和 `AbstractWorkflowService`；不能复制引擎/历史表或硬编码人员。**带审批的样板见 example 四 AppService（写/Query/Workflow/Todo），勿从本 CRUD 单 AppService 形状扩出碎片 Policy/Gate/Attachment 层或专用审批 API。**

## 迁移与安装脚本

- 结构演进：新开 **N+1** 完整 `B<N>`≡`database/install.sql` 与对齐的 `V<N>`；已有受管库 **wipe 再装**。不要往 tip 尾部打补丁，也不要叠旧链 V*。
- 草案可先放 `sql/features/<任务分支>.sql`，评审后再进 `db/migration`。
- `database/install.sql` / 完整安装资源是面向**新空库**的定稿包；演练/增量任务可先只交 Flyway，在安装交付或 Release 前再把新表/菜单并入完整安装并保持一致。不要把增量脚本当成新用户唯一安装路径。

## 最小验证

1. 纯单测覆盖转换、分页 total、权限/归属拒绝、0行更新、事务/状态决策；不启动 Spring 或真实服务。
2. 新增运行模块时，按已授权隔离环境验证 CRUD/逻辑删除/审计和前端交互；需要审批才验证审批。
3. 本参考只描述形状，没有新增运行模块，不能被当成一个已经完成真实 CRUD 验收的示范系统。
