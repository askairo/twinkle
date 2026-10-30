-- Drop unused znder residual table from managed databases (P-scaffold-dead-schema).
-- New empty installs use B21 which omits CREATE TABLE sys_user_supplier.
-- Does NOT rewrite frozen V1–V20 / B13 / B14 / B20.
DROP TABLE IF EXISTS sys_user_supplier;
