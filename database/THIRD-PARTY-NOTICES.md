# Third-party database scripts

`V2__activiti_8_engine.sql` and `V3__activiti_8_history.sql` are unmodified MySQL DDL extracted from the official Maven artifact `org.activiti:activiti-engine:8.0.0`:

- `org/activiti/db/create/activiti.mysql.create.engine.sql`
- `org/activiti/db/create/activiti.mysql.create.history.sql`

Activiti is licensed under Apache License 2.0. These upstream scripts are not claimed as original Twinkle code. See `licenses/Apache-2.0.txt` and <https://github.com/Activiti/Activiti>.

Flyway applies the scripts in order after the Twinkle foundation. Activiti automatic schema changes are disabled; engine version and schema scripts must be reviewed together when upgrading.
