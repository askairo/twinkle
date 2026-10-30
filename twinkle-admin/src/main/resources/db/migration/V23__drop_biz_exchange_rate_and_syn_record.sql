-- Drop unused ExchangeRate / SynRecord stacks from managed databases (P-scaffold-dead-be-orphans Batch1).
-- New empty installs use B23 which omits CREATE TABLE biz_exchange_rate and biz_syn_record.
-- Does NOT rewrite frozen V1–V22 / B13 / B14 / B20 / B21 / B22.
DROP TABLE IF EXISTS biz_exchange_rate;
DROP TABLE IF EXISTS biz_syn_record;
