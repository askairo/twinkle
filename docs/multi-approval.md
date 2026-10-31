# 并行会审与或审

## 规则

- all：同一轮全部审批人通过才推进；any：任一人通过推进并取消其余未办任务。
- 任一人驳回，整个节点退回到允许的已执行前置节点，其余同轮待办取消。重新进入开新轮，全员重新办理；旧轮历史不清除、不继承旧票。
- 不实现加减签/中途换人、串行多实例、任意并行网关、复杂子流程或任意前跳。取消不是通过，也不是表达式跳过。
- 首期名单由业务表单按节点提供账号列表，服务端去重、解析为真实规范账号、验证有效状态；进入后续节点时再次校验有效性。名单在发起时锁定，停用导致下一轮无法进入时应恢复账号或作废重建，不暗中换人。

## 业务与引擎

`biz_application`新增reviewMode/approvalMode（single/all/any）及reviewerList/approverList JSON业务输入，DTO/VO使用reviewers/approvers数组，兼容旧reviewer/approver单账号。single限一人；all/any允许1至30人。账号列表和模式不能在已启动/退回申请中改写。

多审批人字段与 biz_workflow 摘要容量已纳入 tip 完整安装（原增量曾记为 V8/V9）。结构再变开 N+1 完整 B≡install；已有受管库 wipe 再装，不叠旧链补丁。

旧单人申请继续twinkleApplication；出现all/any的申请使用独立twinkleApplicationMulti。初始化只创建缺失定义，不替换已有定义，旧在途保持原版本。多人模板是并行multiInstanceLoopCharacteristics，collection为reviewers/approvers，单人元素为reviewMember/approvalMember，完成条件引用task_review_mode/task_approval_mode。运行变量由业务服务器生成，审批请求的任意variables仍被清空。

发起前检查已部署模型与服务器业务名单/模式绑定；固定或审不能暗中覆盖表单会审，反之亦然；缺集合或不支持条件先失败，不留下半个实例。

## 保留审批角色字典与申请节点契约

通用审批仍读取ProcessConstants.DICT_TYPE_WORKFLOW_ROLE（workflow_role）：字典label作为角色变量key、value为配置账号；启动和每次推进前刷新，经过服务端校验的业务变量显式覆盖同名默认值，客户端任意变量不能越权覆盖。模型绑定校验使用字典与业务融合后的有效变量，不能因DTO未直接带角色key而误拒绝字典赋值。角色配置刷新不改写已经产生的当前轮人员任务。

首个申请节点始终使用ProcessConstants.TASK_APPLY_NODE，显示名称可变；自动提交首节点、申请节点驳回和模板约束不依赖中文名称。前端使用workflowConstants.ts对应契约，单人/多人模板均有常量一致性测试。真实兼容IT验证字典角色在启动与下一节点刷新赋值，以及翻译显示名称不影响首节点识别。

轮次不是执行父节点ID：该ID可能被相邻节点复用。每组新进入的任务生成独立UUID，组内共享，重复snapshot不改已有值；重新进入产生新UUID。历史不回写，完整重启保持task-local快照。

## 并发与任务身份

新界面审批提交taskId，不仅bizModel/bizId。多人节点必须带taskId；当前登录用户/当前轮/活动状态都由服务器验证，不信任DTO assignee。旧轮或已取消任务提交失败，不会误处理同账号的新任务。

WorkflowEntryAppService事务先锁biz_workflow行，再读引擎任务，避免MySQL repeatable-read在等待锁前建立旧快照。申请重提和作废同样参与序列化；或审通过/驳回竞争以先成功提交的有效终局为准，后到明确失败。事务覆盖业务、票、任务取消、流程推进与历史，后续节点校验失败时整票/引擎操作回滚。

为兼容旧客户端，非多人节点仍接受没有taskId的旧请求；新界面总是携带taskId。没有任务身份的旧单人请求不被宣传为具备完整重复请求幂等保护。

业务before/after approval钩子按节点终局票触发，partial all通过票不触发节点完成逻辑；驳回钩子为整节点一次。原单人钩子行为保持。引擎task-local保存twinkleRound/twinkleApprovalMode/twinkleDecision，和引擎历史一起提交，不额外维护一套业务投票表。

## 查询

`GET /activiti/workflow/approval/tasks?bizModel=...&bizId=...`返回每个真实任务、账号、轮次、模式、pending/approved/rejected/cancelled、原因、备注和时间。原progress/record接口保持，增加participants明细，当前审批人摘要聚合所有未办成员。可见性沿用申请人/实际当前或历史办理人/管理员；伪造taskId/非参与者不能查看或操作。

申请列表/detail覆盖选定多人，而非只匹配旧reviewer/approver第一人；仅未来被选但尚未产生任务者的引擎历史可见性仍受原参与人规则约束。

## 前端与验证

配套前端既有本机草稿/原始XML安全边界保留。设计器增加并行all/any/业务表单指定方式及集合/元素变量，使用命令栈组合更新，保留扩展/DI，支持原子撤销。普通业务表单使用账号列表输入（逗号分隔）与模式选择，非组织树/用户搜索组件；服务端真实校验，不是纯客户端数组。

`npm run verify:multi`仅允许本机13384/18141、twinkle_boot4_verify_专用库及匹配运行元数据；会创建保留合成账号/申请/历史，不能在主库运行。所有口令从本地忽略配置/内存生成读取，不输出。先npm ci，再运行可信JDK25的build/integration；默认单测不连外部服务。

真实验收必须覆盖：多人独立身份、all/any、整轮驳回/新轮、历史多人目标、重复和并发提交、重提并发、伪造身份/变量、停用下一轮账号的事务回滚、30人摘要容量、XML/DI、旧单人与旧在途，不能以候选组共享任务或只改completionCondition代替完整功能。

生产、跨平台、旧数据库搬迁、更多复杂BPMN/监听器、附件/扩展信息前端闭环不在本次自动授权范围。
