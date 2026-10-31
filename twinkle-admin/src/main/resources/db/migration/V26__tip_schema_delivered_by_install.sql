-- Tip schema version 26 is delivered by B26__twinkle_install.sql / database/install.sql.
-- This file exists so max(V)===max(B)===26. Fresh installs apply B26 as SQL_BASELINE and
-- do not execute this script. Existing managed databases (Windows / Mac OrbStack, etc.)
-- must wipe and reinstall; there is no supported upgrade path from older B/V chains.
-- Do not append patches here. Next schema change: open B27 ≡ install and matching V27.
SELECT 1;
