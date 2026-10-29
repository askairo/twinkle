# Personal action workbench

The homepage and global reminder share a **personal, positive-count business-action summary**, not a cross-business history table. BizExample onboarding and the general application example expose `approve` and `resubmit`. Zero actions and empty businesses are omitted. Each count is distinct `(model, action, business ID)` documents; different actions are never summed into a supposedly unique grand total.

## API and authorization

- `GET /getInfo` advertises `personalWorkbench: {enabled:true, version:2, mode:"personal-actions", personalOnly:true}`. Version1 was the superseded three-view experiment, not this contract.
- `GET /workbench/capabilities` confirms the authenticated contract.
- `GET /workbench/todos` keeps `data: [{businessType,businessName,actions:[{action,label,count}]}]` and adds top-level `todoTotal`, the authorized distinct `(model, business ID)` document count across all actions in the same response/snapshot. Capabilities/getInfo add `documentTotal:true`; older clients can ignore the extra field. This is not the sum of overlapping action counts. It accepts **no query parameters**. Anonymous callers fail401; attempted identity/delegation/filter inputs fail400. A source failure is an error, not a partial/empty successful summary.
- Existing supplier/application business lists accept optional `todo=approve|resubmit` and ERP-style `personParam=[current exact user ID]`. Person parameters are filters, never grants: a different/multiple subject is rejected403 even for root. Person-without-action and invalid actions fail400. With no todo/person filter, original business behavior remains unchanged.
- Approval means actual active tasks assigned to the authenticated username. Resubmission additionally requires the workflow applicant ID to match the caller. Suspended tasks, drafts, historical votes, skipped tasks and canceled nonvoters do not become personal action items.
- Existing business visibility is intersected through public AppServices. BizExample summary requires existing list/query permissions. The application example keeps its authenticated owner/participant/administrator read policy; no invented permissions or grants are added. Root's broader document read privilege does not become someone else's task assignment.

The three-view-only `/workbench/items` API, initiated/handled scans and associated DTOs were removed from this uncommitted implementation. Original workflow history, business APIs, legacy workbench/MCP statistics, migrations and approval execution are preserved.

## Architecture and bounds

Controller → AppService → Service → Mapper. Activiti owns bounded active-task facts, grouped by model/document/action; business modules own their read policies and minimal batch summaries. No cross-module private Mapper/Service access, private-business SQL joins, write index, background synchronizer or new migration is introduced.

Summary scans active facts in batches (`twinkle.workbench.batch-size`, default200,1..500), filters business visibility before counting, uses a repeatable-read read-only transaction and clears inherited PageHelper state on all exits. It does not scan started/handled history to build the homepage. The same ordered fact windows count distinct visible document IDs with only the previous document ID per model, including documents split across windows; no all-ID collection or independent count request is added. An unexpected order fails explicitly. Business lists materialize the current action ID intersection before applying their existing pagination; empty intersections cannot become unscoped lists. BizExample exports retain that applied action/person filter through the normal report pipeline.

A15-second cooperative budget is checked between active-source windows, not a hard JDBC deadline. Large current-task sets and existing participant-policy queries still have costs; ID intersections use memory/SQL IN parameters. This is not million-row, distributed consistency, production throughput or cross-request snapshot certification. Actions can legitimately change between summary and destination requests.

## Client behavior and verification

Header order is theme → reminder → avatar. Opening/closing the reminder performs no business write or mark-read operation. One shared memory-only store coalesces requests, refreshes visible windows at low frequency, invalidates on mutations and clears/aborts on identity changes. The numeric badge shows1..99,99+ above99, hides at confirmed zero and shows! on errors. Unknown initial results never show a fabricated0. A new client requires valid totals when the server declares `documentTotal`; older v2 servers without the declaration retain their original nonnumeric dot, never an invented client-side sum. Counts are not advertised as real-time.

Navigation applies current-person/action scope on the corresponding business list, page1, clearing conflicting prior filters; transient navigation context is published only after successful route commitment and then consumed. Applied scope survives paging, refresh, drawer close and cached activation. Dirty/busy guards and background-completion isolation remain intact.

Fresh unit, real HTTP/MySQL/Activiti, actual XLSX/MinIO and Chrome evidence is maintained outside the repository. Synthetic zero/outage/legacy browser contracts are identified separately. Earlier three-view and visual-prototype evidence is historical, not proof of this implementation. No commit, merge, push, formal release or protected-preview replacement is implied.
