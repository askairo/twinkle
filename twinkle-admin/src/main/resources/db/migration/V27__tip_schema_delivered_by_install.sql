-- Tip schema version 27 is delivered by B27__twinkle_install.sql / database/install.sql.
-- This file exists so max(V)===max(B)===27. Fresh installs apply B27 as SQL_BASELINE and
-- do not execute this script. Existing managed databases (Windows / Mac OrbStack, etc.)
-- must wipe and reinstall; there is no supported upgrade path from older B/V chains.
-- Do not append patches here. Next schema change: open B28 ≡ install and matching V28.
SELECT 1;
