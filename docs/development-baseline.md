# 开发基线与兼容约束

## 采用状态

固定Activiti9.1.0-alpha.98用于开发，**不用于生产发布**。该选择不等于所有依赖最新版、所有模块全量认证或自动迁移当前工作实例。Boot4和引擎保留为明确目标；不静默退回Boot3、追其他alpha或替换引擎。

## 已验证平台矩阵

| 组件 | 固定/解析版本 |
| --- | --- |
| Java / Maven | Java25 LTS（验证Temurin25.0.4.1+1）/ Maven3.9.x（验证3.9.7） |
| Boot / Framework / Security | 4.0.7 / 7.0.8 / 7.0.6 |
| Activiti artifact / engine schema | 9.1.0-alpha.98 / 9.1.1，二者不是同一版本号 |
| Jackson3 / 旧Jackson2 | 3.2.3 / 2.22.3 |
| MyBatis-Plus / MyBatis / mybatis-spring | 3.5.16 / 3.5.19 / 4.0.0 |
| PageHelper starter / core / JSQLParser | 4.0.0 / 6.1.1 / 5.2 |
| Druid / Flyway core+mysql | 1.2.28 Boot4 starter / 11.14.1，两模块对齐 |
| MySQL / Connector | 9.7 LTS（实测9.7.4）/ 9.7.0 |
| Springdoc / Lombok | 3.0.3 / Boot管理版本（原矩阵解析1.18.46） |

Boot父BOM管理平台，不混用Boot2/3 starter。Lombok显式声明处理器，编译release25。Maven Enforcer在validate阻止非JDK25或非Maven3.9工具链；CLI也在数据库写入/依赖启动前检查实际Java，并仅为子进程对齐项目JDK。

MyBatis-Plus3.5.17移动了IService/ServiceImpl包名；本基线固定3.5.16，不因为补丁号更新而机械修改全部业务import。JWT、Excel等旧工具依赖并未宣称全部追到最新；这些链路仍需专项兼容/安全检查。

## 私有 Maven 包与 platform foundation

主站 Phase 2 消费 `com.twinkle.platform:twinkle-platform-bom:0.0.1-SNAPSHOT` 与聚合 `com.twinkle.platform:twinkle-starter`（plain `twinkle-http-client` 折入聚合 starter）。**不要**再为应用接线退役的独立 GAV `twinkle-http-client-spring-boot-starter`。已发布的 `0.0.1-t0trial.1` / `0.0.1-t0trial.2` 仍留在 GitHub Packages，本卡不删除、不正式 Release。

SNAPSHOT 制品优先经 `askairo/twinkle-platform` 检出后 `mvn install` 到**隔离** `maven.repo.local`（见 `docs/platform-foundation-consume.md`）；不要为该路径改 `~/.m2/settings.xml`。历史 trial 包仍用 repository-scoped GitHub Packages：同仓 CI 可用带 `packages: read` 的 `GITHUB_TOKEN`；跨仓（如 SRM）需 classic PAT `read:packages`。本机若仍解析 Packages，Maven server id 必须为 `github`，settings 在仓库外，勿提交或打印 PAT。

## JSON与缓存

默认MVC和Spring cache使用Jackson3，权限/脱敏serializer与元注解已迁移；共享JsonProperty写入限制保持。Jackson2仅为第三方旧依赖共存，不能把旧databind注解自动视为新HTTP链已生效。

Activiti固定alpha的deploymentResourcesById原键仅含deploymentId。项目通过公开Spring缓存SPI按稳定ResourceReader Bean名分区，不按类名或对象identity；未知reader失败关闭，普通cache不改名。没有fork或关闭引擎缓存/扩展。

Spring cache使用`twinkle:cache:jackson3:v1::`协议前缀和显式类型白名单，Object根writer保留不可变集合类型。旧键自然过期，不FLUSH；RedisTemplate会话/配置保持原协议。业务仍禁null，仅processExtensionsById接受引擎Optional.empty。更多业务类型、多上下文、全部旧缓存过渡不在现有证明中；不同项目应使用独立Redis实例/数据隔离，不能假定默认原始键空间可安全共用。

## 数据迁移

结构交付以 tip 完整快照 **B29≡install** 为准（`db/migration` 仅保留与 tip 对齐的 V29 占位；历史 V1—V23 / 旧 B 已从仓库移除）。已有受管库须 **wipe 再装**；结构再变开 N+1 完整 B≡install，不往 tip 尾部打补丁。

官方运行表类名转换未覆盖历史表时，普通审批可能正常而HistoryService.getValue返回null。V7只转换历史json/longJson类型的旧Jackson类名，不改正文、Blob、ID或schema.version。变更后必须同时检查运行/历史值，不用接口200掩盖数据不可读。

本地专项演练覆盖旧Activiti8真实生成的完成/在途/退回样例、ObjectNode/ArrayNode/longJson、历史VariableUpdate、旧密码/会话/配置/定义保持和完整重启。该演练源/目标MySQL均9.7，**没有认证5.7→9.7数据库搬迁**。

## 组件取舍与未认证范围

- API文档使用Springdoc3，不再引入旧Knife4j Boot3壳；本地Actuator保留，旧Boot Admin客户端不在本开发基线中。
- 独立配套前端保持既有HTTP契约；BPMN可视化设计器不属于这次基础组件收敛。
- Docker配置是开发模板，版本与数据卷身份已更新，当前没有真实Docker验收；旧MySQL卷不能直接挂入新版本。
- 本机旧Redis仅用于受控开发测试，不是受支持版本或长期稳定性认证；生产必须另做受支持Redis/权限/安全验证。
- Linux/macOS、生产、所有工具/业务模板、复杂并行会签、真实数据/文件迁移、完整历史/依赖/许可证审计保持独立验收，不因开发采用alpha而取消。
