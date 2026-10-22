-- Twinkle foundation entity alignment. Existing data is retained.
ALTER TABLE `sys_user_platform_store` ADD COLUMN `user_id` BIGINT NULL;
ALTER TABLE `sys_user_extend_property` ADD COLUMN `user_id` BIGINT NULL;
