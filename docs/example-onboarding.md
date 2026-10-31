# 业务功能示例样板（开发分支）

独立业务模块：业务功能示例主从资料、多联系人、可选资质、两级审批及真实列表/详情/编辑/审批弹框。不是通用申请换名；没有银行账户、账期、评级、已审变更、启停或作废。

**KEEP**：表/列 `biz_example*`、字段如 `bizExampleName`、流程 key `twinkleBizExampleOnboarding`、节点 `task_biz_example_*` 保留历史前缀；包 `com.twinkle.example`、HTTP `/examples`、权限 `example:*`。公开 AppService 仅写 / Query(+export) / Workflow / Todo 四件；审批推进/驳回/作废走通用 `/activiti/workflow/approval*`，无业务专用审批端点。

## 初始化与权限

业务功能示例表/菜单/角色占位/创建幂等已纳入 tip **B27≡install**。新环境走 tip install；已有受管库 wipe 再装。结构再变开 N+1，不叠旧链。

- 页面权限：`example:list/query/add/edit/remove/submit/approve/download/manage`。普通角色不自动获得权限；查看/办理角色需配好list/query及相应动作权限。manage只扩大查看范围，不赋予冒领他人任务/改他人资料的能力。
- `workflow_role`字典的label为`example_review_role`、`example_approve_role`，value分别填有效系统账号。不是系统权限角色，也不是客户端自由选人。
- tip 安装中空白`workflow_role`项种子为默认 bootstrap 账号`admin`，便于样板提交冒烟；已配置非空值保留。角色缺失、重复或停用仍拒绝提交/推进。可在配置中心改成其他有效账号。普通申请与现有流程定义保留，样板独立key为`twinkleBizExampleOnboarding`。

## 生命周期

本人保存草稿或保存并提交。资料审核→准入复核→通过；驳回统一退回申请人，填写原因后修改并在同一实例重提，两级重新办理。草稿至少名称，提交时所有保留联系人需姓名及电话或邮箱，至少一位有效联系人。主联系人最多一位。

草稿/退回仅本人可编辑/提交；审批中/通过资料只读。仅从未提交草稿可逻辑删除，联系人一起逻辑删除、解除资质关系，不物理删除存储文件。共享查看不授予通用补充审批记录或作废权限。

未通过：申请人、当前/历史审批参与者、授权管理者可见；通过：拥有查看权限者可见。列表、计数、详情、历史与关联资质保持同范围；审批仍要求approve权限及当前真实taskId，管理员也不能冒领别人的任务。

## 保存与附件

- 编号服务端发号且唯一，允许断号不回收；同名仅提示，有值信用代码在未删除记录中唯一。
- HTTP主键字符串保证JavaScript长ID精度；更新传revision，旧编辑器不能覆盖新版本。列表保留数据库total，状态计数与查询使用同过滤/同数据范围。
- 前端每份新建表单生成createRequestKey，同一内容/提交意图重试返回已提交ID；数据库唯一键处理并发，冲突回滚后才读取赢家。复用键而改变输入会拒绝，删除后也不复活旧请求。旧客户端省略键保持传统创建语义，不保证创建重试幂等。
- 资质最多10份，PDF/JPEG/PNG，上传接口限制单份20MiB；界面预检小于20MiB，服务端绑定检查上传归属、MIME及文件头。它不是杀毒或完整PDF安全认证，文件只经认证下载，不嵌入原始HTML或做公共桶预览。
- 保留原个人文件归属规则；其他人必须经存在的业务关联、业务可见性和download权限授权。读取某文件不等于可以借用它绑定新资料。
- 旧`/common/attachment`入口排除/拒绝受保护模型的查询、导出、读取、修改、删除，不能绕过审批中只读规则；公共Service内部业务调用仍可管理关联。

## API

基路径`/examples`：GET分页、GET`/tabs`、GET`/{id}`、POST创建、PUT`/{id}`、DELETE`/{id}`、POST`/{id}/submit`、GET`/duplicate-name`、POST`/export`。审批/作废走通用`/activiti/workflow/approval*`，不另开业务专用端点。创建/更新可带query参数`submit=true`进行原子保存提交；失败回滚主从/关系/引擎，界面保留输入。

新增DTO只接收可编辑字段、联系人、qualificationFileIds、revision、createRequestKey，不接受身份、业务状态或引擎变量。通用审批HTTP也默认清空任意客户端variables；已注册业务读策略只对业务功能示例流程生效，其他流程仍用参与者规则、默认退回上一历史节点。

## 已验证范围与边界

完整Java测试/隔离打包；真实MySQL/Flyway、MinIO及独立账号HTTP闭环（包括权限、并发创建/保存提交、伪造文件/变量、原实例重提与原单人/all/any回归）；Chrome真实新建/编辑/资质上传下载/审批弹框/退回重提、暗色与390px布局。Chrome业务流程使用测试管理员，独立账号授权由真实HTTP另验，不混称三账号Chrome验收。

验收脚本和登录材料目前为本机忽略文件，项目结果记录在外部任务文档；这不等于跨机器自动验收/生产认证。当前工作分支未自动提交/推送/合并或部署。旧多选v-model警告与设计器大chunk提示保持原有边界，不借本任务扩为全仓清理。
