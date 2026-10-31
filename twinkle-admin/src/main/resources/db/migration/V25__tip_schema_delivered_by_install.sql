-- Tip schema version 25 is delivered by B25__twinkle_install.sql / database/install.sql.
-- This file exists so max(V)===max(B)===25. Fresh installs apply B25 as SQL_BASELINE and
-- do not execute this script. Existing managed databases (Windows / Mac OrbStack, etc.)
-- must wipe and reinstall; there is no supported upgrade path from older B/V chains.
-- Do not append patches here. Next schema change: open B26 ≡ install and matching V26.
SELECT 1;
