# 当前入口政策（并发 / 对象流 / 审批身份）

> 本页只描述 **当前入口**；不复述删除过程或旧接口清单。改前全文见 Git 历史或 Obsidian `history/` 快照。

当前源码以本页列出的入口为准。第三方 SDK 自身方法不属于本仓库入口。

## 并发与调度

| 能力 | 当前入口 |
| --- | --- |
| 即时任务 / 报表导出 / Excel 上传 / 状态计数聚合 | `utils.concurrent.ContextAwareAsyncExecutor` |
| 登录/注册/退出及操作日志（固定延迟） | `utils.concurrent.DelayedAsyncExecutor` |

- 现有 execute/submit/CompletableFuture 调用的 SecurityContext、RequestContext、TTL 传递与复用清理有回归测试。
- ShutdownManager 直接关闭同一个调度池。
- 保留既有异常语义：不等待 Runnable 记录异常；Callable 等待异常时返回 null；聚合无成功结果抛错。`awaitAllWithin` 只限制等待，不宣称已提交工作被取消。

## 对象流与文件工具

对象存储 SPI 使用 `OSSService.openObjectStream(bucket, object)`。调用方负责 try-with-resources 关闭；MinIO 使用可关闭响应，阿里提供者将专用客户端绑定到流的生命周期，正常/失败/重复关闭路径均有测试。SDK 自身 getObject 不改名；`IFileManager` 的单参数读取方法不是兼容壳。

当前 FileManager、FileUtils 字节读取与 MinIO Base64 读取都走新 SPI；业务访问仍先经 `FileStorageAppService` 授权，不把底层读流当作匿名下载入口。本地下载使用显式路径的 `FileUtils.writeBytes(filePath, OutputStream)`；对象写入走 OSS 授权路径。未认证全部云图片处理/可选集成功能。

## 审批与业务表单

当前方案是 BPMN 流程设计器、独立业务表单/业务表，以及统一审批入口；通用申请、业务示例、单人/all/any、驳回/重申/历史规则按各业务与引擎契约运行。钉钉侧保留消息发送能力；不提供用户目录同步服务入口。

## 身份请求字段

`StartWorkflowDTO` / `ApprovalInfo2DTO` / 内部 `ApprovalInfoDTO` 均不含可伪造的申请人或审批人身份字段。身份由服务器会话确定；即使采用宽松未知属性解析，客户端提交的 `assignee`/`approverId`/`approverName`/`applicant*` 也不会成为可写身份。授权、taskId、当前轮与状态校验继续有效，不修改引擎历史快照。

## 验证

普通 Maven clean verify 运行编译与单测；写库 compatibility-it 仍需显式隔离配置，不得用默认跳过该 IT 声明已运行。契约测覆盖入口类/Mapper 资源、历史表仍在 install 快照、身份不可伪造、即时/延迟上下文与池生命周期，以及两种存储提供者与现有调用方的流所有权。已在运行的实例不会仅因源码清理自动切换产物，部署或重启需另获许可。
