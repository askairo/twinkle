# 业务功能示例导出与本人导出中心

## 使用

业务功能示例（Example）列表的“导出”提交**已应用**的关键词/状态/时间筛选，忽略当前页与尚未查询的输入。需要现有`example:list`和`example:query`，不自动扩大角色权限。默认每批1000条，最大10万条；超过限制明确失败要求缩小筛选，不截断后报告成功。

返回异步任务ID（字符串）后，可在“导出中心”查看本人任务、生成下载链接。后台读取执行时可见记录，不是时间点数据库快照。导出内容为 Example 主表11列，不含联系人子表、资质原件、审批历史或内部身份字段。

## 接口

- `POST /examples/export`：query参数与列表相同，响应`data`为精确任务ID。
- `GET /common/report/capabilities`：当前服务是否已接入导出中心；前端不在旧服务上冒认支持。
- `POST /common/report/list?pageNum=1&pageSize=20`：JSON仅接受名称、状态集合、创建起止时间；服务端固定本人/ID倒序与真实total。
- `GET /common/report/{id}`：本人任务当前状态。
- `POST /common/report/{id}/download-link`：本人成功任务、当前业务权限有效时即时签发60秒私有下载链接。响应禁止缓存，不存入任务、日志或前端持久存储。

任务与普通文件入口都校验报表归属，管理员也不能旁路他人的报表。签名URL是短时持有者能力：有效期内得到链接的人可以访问，因此不要转发或记录；链接过期后需重新授权生成。

## 实现

`ExampleController -> ExampleQueryAppService.export -> ReportTaskAppService`复用原报表工具。Example 数据继续经`ExampleQueryAppService.list`、Service/Mapper使用原可见范围，Assembler处理查询快照/Excel白名单和分页元数据。ID、信用代码写文本，用户文本不写为公式。

报表工具状态：WAITING → RUNNING → SUCCESS/FAIL。提交拒绝、空文件ID或异常均进入失败闭环；外层事务存在时只在提交后调度。查询/转换异常不返回伪造成功，用户失败提示不包含SQL/凭据或底层异常。每用户每实例最多3个活动任务；这不是多实例严格分布式配额。

默认路径采用现有`EasyExcelAppService`分页写临时文件，完成后经系统公开`FileTransferAppService`通用上传到配置的私有存储，并清理临时文件。MinIO SDK可自行分片；不调用阿里OSS专属分片客户端。空数据也有真实列头，文件元数据保存XLSX MIME与原始创建人。

复用`biz_report_task`，流水号为EXP+UUID，不依赖缺失的业务编码规则，不新增/修改已应用迁移。文件授权扩展点`BusinessFileReadPolicy.requireAccess`可先行否决受保护文件，普通个人/业务关联文件规则保持。

`twinkle.report.page-size`可调整内部批次（1—5000，默认1000）。导出中心使用共享表格/分页/主题与工作标签：只在活动标签且有未完成任务时轮询，离开/卸载取消请求，签名只保存在组件内存并到期移除。

## 已验证与限制

单元/完整隔离构建、真实异步HTTP/MySQL/MinIO、分页批次、精确Excel内容/文本公式、三种主体的归属拒绝、零数据列头、实际签名过期、桌面/手机Chrome与临时文件清理均有独立证据。验证不是生产或大规模性能认证。

不提供跨人代下载、联系人/附件多Sheet、定时导出或任务取消。应用启动时将残留的WAITING/RUNNING经既有CAS收成FAIL（进程中断收口），不自动重试、不伪造SUCCESS；导出中心失败说明区分普通失败与中断收口，用户自行重新导出。成功上传后若数据库不可用可能留下未关联对象，不自动物理删除历史/孤立文件。
