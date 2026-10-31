# 弃用入口退役与迁移（当前政策）

> 本页只列 **当前入口与仍保留的历史表边界**；逐步删除过程不在此复述。改前全文见 Git 历史或 Obsidian `history/docs-tip-current-cut-20261031-152115/be-tip/deprecated-retirement.md`。

当前源码不再保留项目自有的弃用兼容壳。删除旧入口前须已迁移仓库调用、测试和文档，不通过去掉注解继续保留旧实现。第三方 SDK 本身的方法不属于本仓库删除对象。

## 并发与调度

| 旧入口（已删除） | 当前入口 |
| --- | --- |
| `common.async.AsyncManager` | `utils.concurrent.DelayedAsyncExecutor` |
| `utils.concurrent.AsyncTaskExecutor` | `utils.concurrent.ContextAwareAsyncExecutor` |
| `utils.concurrent.AsyncSecurityExecutor` | `utils.concurrent.ContextAwareAsyncExecutor` |

- 即时任务、报表导出、Excel上传和状态计数聚合统一使用ContextAwareAsyncExecutor；现有execute/submit/CompletableFuture调用的SecurityContext、RequestContext、TTL传递与复用清理有回归测试。
- 登录/注册/退出及操作日志使用DelayedAsyncExecutor，保留固定延迟与安全上下文清理；ShutdownManager直接关闭同一个调度池。
- 保留既有异常语义：不等待Runnable记录异常；Callable等待异常时返回null；聚合无成功结果抛错。`awaitAllWithin`只限制等待，不宣称已提交工作被取消。

## 对象流与文件工具

对象存储SPI使用`OSSService.openObjectStream(bucket, object)`，不再声明旧的双参数getObject。调用方负责try-with-resources关闭；MinIO使用可关闭响应，阿里提供者将专用客户端绑定到流的生命周期，正常/失败/重复关闭路径均有测试，不再提前关闭后让上层读取失效流。SDK自身getObject不改名，IFileManager的单参数读取方法不是已删除的SPI兼容壳。

当前FileManager、FileUtils字节读取与MinIO Base64读取都走新SPI；业务访问仍先经FileStorageAppService授权，不把底层读流当作匿名下载入口。无调用的writeImportBytes包装已删除，显式本地目录写入用FileUtils.writeBytes(data, path)。未认证全部云图片处理/可选集成功能。

## 已下线的旧动态表单

不再提供旧`/task/list`、`/task/formDataShow/{taskID}`、`/task/formDataSave/{taskID}`，也不提供其基于BPMN FormProperty渲染/保存控件值的Service/DTO/Entity/Mapper。它们不属于当前选定方案，不建立另一套兼容动态表单。

保留的是BPMN流程设计器、独立业务表单/业务表，以及统一审批入口；通用申请、供应商、单人/all/any、驳回/重申/历史规则不变。仅旧映射Service使用的钉钉用户关联孤岛一并移除，其他有效消息能力不扩大重构。

历史表`act_workflow_formdata`、`sys_user_dingtalk`及已应用迁移原样保留，不删除历史数据、不修改checksum；移除Java映射不表示物理删表。外部若仍调用旧接口或依赖旧Java类型，需要迁移到正式业务接口，不能依靠本版本继续提供旧动态表单能力。

## 身份请求字段

StartWorkflowDTO不再包含历史applicant/applicantName/applicantId/applyDept字段，ApprovalInfo2DTO不再包含assignee/approverId/approverName。身份由服务器会话确定，当前客户端不应提交这些字段；即使采用宽松未知属性解析，也不会成为可写身份。授权、taskId、当前轮与状态校验继续有效，不修改引擎历史快照。

## 验证

普通Maven clean verify运行编译与单测；写库compatibility-it仍需显式隔离配置，不得用默认跳过该IT声明已运行。新增单测覆盖旧类/Mapper资源消失、历史迁移仍存在、身份不可伪造、即时/延迟上下文与池生命周期，以及两种存储提供者与现有调用方的流所有权。已在运行的实例不会仅因源码清理自动切换产物，部署或重启需另获许可。
