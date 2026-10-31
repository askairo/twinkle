# Third-party database scripts

`V2__activiti_8_engine.sql` and `V3__activiti_8_history.sql` are unmodified MySQL DDL extracted from the official Maven artifact `org.activiti:activiti-engine:8.0.0`:

- `org/activiti/db/create/activiti.mysql.create.engine.sql`
- `org/activiti/db/create/activiti.mysql.create.history.sql`

Activiti is licensed under Apache License 2.0. These upstream scripts are not claimed as original Twinkle code. See `licenses/Apache-2.0.txt` and <https://github.com/Activiti/Activiti>.

`V6__isolated_activiti_9_1_upgrade.sql` combines these official MySQL upgrade steps from the fixed Activiti `9.1.0-alpha.98` tag under `activiti-core/activiti-engine/src/main/resources/org/activiti/db/upgrade/`:

- `activiti.mysql.upgradestep.800.to.810.engine.sql`
- `activiti.mysql.upgradestep.800.to.810.history.sql`
- `activiti.mysql.upgradestep.810.to.813.engine.sql`
- `activiti.mysql.upgradestep.813.to.814.engine.sql`
- `activiti.mysql.upgradestep.814.to.815.engine.sql`
- `activiti.mysql.upgradestep.815.to.910.engine.sql`
- `activiti.mysql.upgradestep.910.to.911.engine.sql`

The combined migration is derived from upstream Apache-2.0 scripts, not claimed as original engine DDL. Source: <https://github.com/Activiti/Activiti/tree/9.1.0-alpha.98/activiti-core/activiti-engine/src/main/resources/org/activiti/db/upgrade>.

The historic JSON class-metadata compatibility SQL (formerly applied as a Flyway V7 migration; retained only as a test fixture under `twinkle-admin/src/test/resources/fixtures/historic-json-metadata-compat.sql` after history slim) is a Twinkle-owned supplement; it is **not** described as an unmodified official script or an upstream-published fix. Live `db/migration` keeps only tip-aligned V28.

`install.sql` and the byte-identical current `db/install/B28__twinkle_install.sql` (tip complete snapshot only; historical B/V chains removed) are consolidated installation forms derived from these Apache-2.0 engine scripts and the reviewed final engine structure. Indexes/foreign keys and current columns are integrated into CREATE TABLE, and initial schema metadata describes a fresh 9.1.1 schema. They are modified derivatives, not unmodified upstream files and not original Twinkle engine DDL. The same Apache-2.0 notice and license apply.

Fresh databases execute the complete installation once. Existing managed development databases retain the ordered migration scripts and their original checksums. Activiti automatic schema changes are disabled; engine version and schema scripts must be reviewed together when upgrading.
