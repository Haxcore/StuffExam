-- 考试配置表
ALTER TABLE `exam_config` ADD COLUMN `alg_fail_reason` VARCHAR(1024) DEFAULT NULL COMMENT '算法试题生成失败原因' AFTER `test_state`;