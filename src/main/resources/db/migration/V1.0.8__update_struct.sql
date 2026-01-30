-- 考试配置表
ALTER TABLE `exam_config` ADD COLUMN `has_update` tinyint(2) DEFAULT 0 COMMENT '考试配置是否更新' AFTER `ots_exam_id`;