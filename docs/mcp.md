# Optional MCP server

Twinkle's MCP adapter is **disabled by default in every profile**. Enable it explicitly with `TWINKLE_MCP_ENABLED=true` only in an isolated environment. Supported configuration is the fixed `/mcp` endpoint with `STREAMABLE` / `SYNC`; alternate modes are not certified. This is not an OAuth authorization server or a service-account integration.

## Security boundary

- Every initial HTTP request uses the existing platform JWT. Missing/invalid credentials are not anonymous MCP access.
- The server extracts the current authenticated subject for each HTTP request and passes a credential-free authorization snapshot through trusted SDK transport context. Client tool arguments, `_meta` and stale worker context cannot supply identity.
- Tool execution restores security/request/permission context after success or failure. No global inheritable security context or Reactor hook is installed.
- Streamable sessions are bound to both user ID and platform login session. Cross-user/login POST, GET/replay and DELETE cannot reuse a session. The registry is bounded to256 sessions and10-minute request-idle lifetime.
- Only continuations of the same server-authenticated request may complete async/error responses; client headers do not forge the proof.

## Tools

Existing wire names remain `search_erp_users`, `list_erp_departments`, `list_erp_roles`, `get_todo_counts`; there are no messaging/DingTalk tools.

Directory queries require the respective `system:user:list`, `system:dept:list` or `system:role:list` permission and retain the existing Service data scope. Results contain at most100 minimal directory items; department results are not necessarily a complete tree. Keywords are at most64 characters. Adapter code calls public system AppServices and converts through Assemblers.

`get_todo_counts` requires `userId` to equal the current authenticated subject, even for root. `includeOther=true` is rejected; it does not authorize delegation. Existing REST workbench contracts are separate and were not expanded or certified by this MCP change. JSON integer clients must preserve exact long IDs.

## Verification limits

Authentication/ownership guards, context restoration, worker reuse, session ownership/capacity/expiry, directory permissions/pagination cleanup and task counts have isolated unit coverage. The default-disabled scaffold also boots and runs the real supplier/export workflows.

**The explicitly enabled MCP server has not completed real protocol end-to-end acceptance.** Unit tests and default-off application health are not proof of enabled initialize/tools/call/stream behavior. Keep disabled unless performing the separately scoped protocol verification; do not describe this as production/OAuth/multi-instance security certification.
