# HTTP 客户端并入 twinkle-starter（迁移说明）

## 结论

独立发布的 `com.twinkle.platform:twinkle-http-client-spring-boot-starter`（及底层 `twinkle-http-client` / `twinkle-http-client-spring-boot-autoconfigure`）**不再发布新版本**。已发布的 trial 坐标（含 `0.0.1-t0trial.1` / `0.0.1-t0trial.2`）保留在 GitHub Packages，**不从 registry 删除**。

HTTP 装配已并入聚合制品：

- 入口：`com.twinkle.platform:twinkle-starter`
- 实现：`twinkle-starter-autoconfigure`（`OkHttpClients` + `OkHttpClientAutoConfiguration`）
- 共享类型仍在：`twinkle-common`（`com.twinkle.common.utils.http.*` 等），**不**把 common 挪进 starter

## 主站用法

`twinkle-admin` 只需依赖：

```xml
<dependency>
  <groupId>com.twinkle.platform</groupId>
  <artifactId>twinkle-starter</artifactId>
</dependency>
```

即可获得 `OkHttpClient` 自动配置。配置项不变：`http.client.connect-timeout` / `http.client.read-timeout`。

## common 约束

- `twinkle-common` **不得**依赖独立 HTTP GAV。
- `twinkle-common` **不得**依赖 `twinkle-starter` 或 `twinkle-starter-autoconfigure`（保持 #9 解除的 common→autoconfigure 泄漏）。
- common 只保留共享类型与工具；HTTP Spring 装配属于 starter。

## 外部消费者

原先直接依赖独立 HTTP starter 的工程，改为依赖 `twinkle-starter`。同仓库 CI 用 `GITHUB_TOKEN` + `packages: read`；跨私有仓仍用 classic PAT `read:packages`（见 [development-baseline.md](development-baseline.md)）。

## 退役目录

仓库中 `twinkle-http-client*` 目录仅保留弃用说明与历史 POM，不再作为规范源码或发布入口。
