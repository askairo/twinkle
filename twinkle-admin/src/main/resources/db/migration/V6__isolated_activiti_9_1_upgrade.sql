-- ISOLATED ALPHA COMPATIBILITY PROBE ONLY; not approved as the released scaffold baseline.
-- Official Activiti 9.1.0-alpha.98 MySQL upgrade steps, in schema-version order.
-- Source: https://github.com/Activiti/Activiti/tree/9.1.0-alpha.98/activiti-core/activiti-engine/src/main/resources/org/activiti/db/upgrade
-- Apache-2.0; see database/licenses/Apache-2.0.txt. Existing V1-V5 are unchanged.

-- activiti.mysql.upgradestep.800.to.810.engine.sql
alter table ACT_RU_IDENTITYLINK add column DETAILS_ LONGBLOB;

-- activiti.mysql.upgradestep.800.to.810.history.sql
alter table ACT_HI_IDENTITYLINK add column DETAILS_ LONGBLOB;

-- activiti.mysql.upgradestep.810.to.813.engine.sql
update ACT_GE_PROPERTY set VALUE_ = '8.1.3' where NAME_ = 'schema.version';

-- activiti.mysql.upgradestep.813.to.814.engine.sql
alter table ACT_RU_IDENTITYLINK drop FOREIGN KEY ACT_FK_TSKASS_TASK;
SET @sql = (
  SELECT IF(
    EXISTS(
      SELECT 1
      FROM INFORMATION_SCHEMA.STATISTICS
      WHERE TABLE_SCHEMA = DATABASE()
        AND TABLE_NAME = 'ACT_RU_IDENTITYLINK'
        AND INDEX_NAME = 'ACT_IDX_IDENT_LNK_TASK'
    ),
    'DROP INDEX ACT_IDX_IDENT_LNK_TASK ON ACT_RU_IDENTITYLINK',
    'DO 0'
  )
);

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

create index ACT_IDX_IDENT_LNK_TASK on ACT_RU_IDENTITYLINK(TASK_ID_ ASC);
ALTER TABLE ACT_RU_IDENTITYLINK ADD CONSTRAINT ACT_FK_TSKASS_TASK FOREIGN KEY (TASK_ID_) REFERENCES ACT_RU_TASK(ID_);

SET @sql = (
  SELECT IF(
    EXISTS(
      SELECT 1
      FROM INFORMATION_SCHEMA.STATISTICS
      WHERE TABLE_SCHEMA = DATABASE()
        AND TABLE_NAME = 'ACT_RE_PROCDEF'
        AND INDEX_NAME = 'ACT_IDX_RE_PROCDEF_DEPLOYMENT_ID'
    ),
    'DROP INDEX ACT_IDX_RE_PROCDEF_DEPLOYMENT_ID ON ACT_RE_PROCDEF',
    'DO 0'
  )
);

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

create index ACT_IDX_RE_PROCDEF_DEPLOYMENT_ID on ACT_RE_PROCDEF(DEPLOYMENT_ID_ ASC, ID_ ASC);

update ACT_GE_PROPERTY set VALUE_ = '8.1.4' where NAME_ = 'schema.version';

-- activiti.mysql.upgradestep.814.to.815.engine.sql
update ACT_GE_PROPERTY set VALUE_ = '8.1.5' where NAME_ = 'schema.version';

-- activiti.mysql.upgradestep.815.to.910.engine.sql
update ACT_RU_VARIABLE
   set TEXT2_ = replace(TEXT2_, 'com.fasterxml.jackson.', 'tools.jackson.')
 where TEXT2_ like 'com.fasterxml.jackson.%';

update ACT_GE_PROPERTY set VALUE_ = '9.1.0' where NAME_ = 'schema.version';

-- activiti.mysql.upgradestep.910.to.911.engine.sql
alter table ACT_RU_TASK
    add column CLAIM_TOKEN_ varchar(64);

create index ACT_IDX_TASK_CLAIM_TOKEN on ACT_RU_TASK(CLAIM_TOKEN_);

update ACT_GE_PROPERTY set VALUE_ = '9.1.1' where NAME_ = 'schema.version';
