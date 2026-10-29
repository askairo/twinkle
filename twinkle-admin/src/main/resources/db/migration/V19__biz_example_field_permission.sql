-- P-field-permission: seed bizExample column permissions + clear neutralize attachment biz_type residue.
-- Additive only; V1–V18 / B* unchanged. Does not rewrite DataScope or FeatureScope.

-- 1) Attachment biz_type residue (TYPE was still supplier_qualification after V18 biz_model rename).
UPDATE biz_common_attachment
SET biz_type = 'biz_example_qualification',
    update_by = 'bootstrap',
    update_time = NOW()
WHERE biz_type = 'supplier_qualification';

-- 2) Seed 1–2 column permission keys on admin role (catalog for role UI / non-admin assignment).
-- Admin runtime still sees all via isAdmin() / columnPermissions=* ; keys exist for demo & role config.
INSERT INTO sys_role_column (role_id, permission_column, create_by, create_time, is_del, remark)
SELECT 1, 'bizExample:creditCode', 'bootstrap', NOW(), 0, 'P-field-permission: serialize+annotate demo'
WHERE NOT EXISTS (
  SELECT 1 FROM sys_role_column
  WHERE role_id = 1 AND permission_column = 'bizExample:creditCode' AND IFNULL(is_del, 0) = 0
);

INSERT INTO sys_role_column (role_id, permission_column, create_by, create_time, is_del, remark)
SELECT 1, 'bizExample:address', 'bootstrap', NOW(), 0, 'P-field-permission: serialize+annotate demo'
WHERE NOT EXISTS (
  SELECT 1 FROM sys_role_column
  WHERE role_id = 1 AND permission_column = 'bizExample:address' AND IFNULL(is_del, 0) = 0
);
