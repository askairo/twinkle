-- Twinkle isolated compatibility supplement, not an unmodified upstream upgrade script.
-- The official runtime conversion in V6 leaves old JSON historical class metadata behind.
-- Activiti9/Jackson3 otherwise attempts to materialize Jackson2 nodes and returns null on error.
-- Only metadata for native JSON variable types is changed; JSON text/blob payloads are untouched.
-- Keep all applied migrations, schema.version, process/definition IDs and history rows intact.

UPDATE ACT_HI_VARINST
   SET TEXT2_ = REPLACE(TEXT2_, 'com.fasterxml.jackson.', 'tools.jackson.')
 WHERE VAR_TYPE_ IN ('json', 'longJson')
   AND TEXT2_ LIKE 'com.fasterxml.jackson.%';

UPDATE ACT_HI_DETAIL
   SET TEXT2_ = REPLACE(TEXT2_, 'com.fasterxml.jackson.', 'tools.jackson.')
 WHERE VAR_TYPE_ IN ('json', 'longJson')
   AND TEXT2_ LIKE 'com.fasterxml.jackson.%';
