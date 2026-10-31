-- Tip schema version 24 is delivered by B24__twinkle_install.sql / database/install.sql.
-- This file exists so max(V)===max(B)===24. Fresh installs apply B24 as SQL_BASELINE and
-- do not execute this script. Existing managed databases (Windows / Mac OrbStack, etc.)
-- must wipe and reinstall; there is no supported upgrade path from older B/V chains.
-- Do not append patches here. Next schema change: open B25 ≡ install and matching V25.
SELECT 1;
