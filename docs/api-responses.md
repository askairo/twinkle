# API响应契约

## 统一命名与兼容边界

普通响应使用`ApiResult<T>`，分页响应使用`PageResult<T>`；专用响应类名称不变。分页的T仍表示完整rows容器，例如`PageResult<List<UserVO>>`，不是隐式改成单行类型。

本次只统一Java类名及引用，不改变HTTP JSON、工厂、分页或业务行为，不提供旧名兼容壳。依赖方须更新Java导入并重新编译；OpenAPI中由类名生成的组件名称相应更新。旧Java二进制、原生序列化及携带全限定类型名的持久化数据不属于此次兼容承诺；运行旧JAR不会自动升级，也不清理其产物。

统一采用`ApiResult<T>`，不再使用HashMap型`AjaxResult`或重复的`R<T>`。Controller声明实际业务类型，无数据时使用`Void`；不要用Object或任意扩展Map隐藏实际字段。

## 工厂语义

```java
ApiResult<String> data = ApiResult.success("业务字符串");
ApiResult<Void> message = ApiResult.success("导入完成", null);
ApiResult<Void> empty = ApiResult.success();
ApiResult<Void> operation = ApiResult.fromRows(affectedRows);
ApiResult<Void> failure = ApiResult.error(403, "无权读取该记录");
```

- 单参数`success(T)`始终是业务数据，包括String。原`success(String message)`重载已删除，消息使用双参数工厂。
- `code/msg/data`为标准信封；null data省略，空数组仍输出。消息为null时仍保留msg字段。
- 受影响行数正数成功，零和负数失败；操作响应不虚标Integer data。
- BaseController只保留默认成功和统一`toAjax(int/boolean)`；没有`toAjaxNew`兼容别名。
- 保留既有业务码与HTTP状态映射，不能假设二者相同。例如现有认证失败响应仍可为HTTP200、业务code401。

## 特殊端点保持既有字段位置

| 端点 | 明确响应类型 / 字段 |
| --- | --- |
| `/login`、个人修改密码 | LoginResponse，顶层token / pwd_expire；失败不返回凭据 |
| `/getInfo` | SessionInfoResponse，顶层user / roles / posts / permissions / platformStores / columnPermissions / 可选personalWorkbench |
| `/captchaImage` | CaptchaResponse，顶层captchaEnabled / uuid / img；禁用时不伪造challenge |
| `/system/user/profile` | ProfileResponse，data为用户，roleGroup / postGroup仍在顶层 |
| 用户编辑与授权 | UserEditorResponse / UserRoleResponse，保留roleIds / postIds及user / roles字段 |
| 角色菜单、部门树 | RoleMenuResponse / RoleDeptResponse，顶层checkedKeys和menus / depts |
| `/common/upload`、`/common/uploads` | LocalUploadResponse / LocalUploadsResponse，保留原字段及多文件逗号字符串；失败由现有全局处理器输出原500业务码/msg |
| `/workbench/todos` | PersonalTodoResponse，data为v2行动组数组，todoTotal仍为同快照跨行动单据去重总数 |

纯展示映射归对应`domain/assembler`。特殊响应不是任意键扩展口，不增加`put`或JsonAnyGetter。DTO/VO序列化也必须继续隐藏密码与历史密码。

生成器详情使用GenTableInfoVO（data内info / rows / tables）；模板预览的Map<String,String>确实代表动态模板文件名到源文本。二者不等于恢复任意对象响应Map，也不改变生成写盘或权限策略。（RuoYi 缓存监控 CacheInfoVO 已随 P-scaffold-dead-monitor-ruoyi 删除。）

历史配置键查询及编码生成接口原先将字符串放在msg，本次显式保留；不要因工厂重载删除而悄悄迁入data。

分页仍用PageResult<List<行视图>>，T表示完整rows容器；code/msg/rows/total位置不变。Controller和模板显式声明行模型，total字段与构造参数均为long，不将总数截断为int。构造签名变更要求依赖模块重新编译，不宣称旧二进制SDK兼容。页大小边界、reasonable和排序策略未在本次类型治理中改变。

BaseEntity/BaseDTO中无调用的管理员硬编码兜底方法已删除；审计信息应由现有可信业务路径填写。本次不调整请求字段绑定、审计字段类型或数据权限SQL。

## 前端与验证边界

`src/api`维护具体信封类型；request返回整个响应，不自动解包或摊平data，也不接受任意索引签名代替端点字段。保留401清理、会话隔离和feature-specific数据验证。

本批以隔离编译、单测、Jackson3/Fastjson实际JSON、Swagger模型解析验证源码协议。未替换运行预览、未启动新服务，不等于已对运行中的`/v3/api-docs`或所有端点做实机验收。

后续正式打包应使用干净的隔离输出，不能把受保护旧target/JAR当成新版本；这些原运行产物有意保留，不属于此次源码退役清理。
