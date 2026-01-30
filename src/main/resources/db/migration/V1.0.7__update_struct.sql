-- 考试配置表
ALTER TABLE `exam_config` ADD COLUMN `ots_exam_id` VARCHAR (255) DEFAULT NULL COMMENT 'OTS考试id' AFTER `alg_task_id`;