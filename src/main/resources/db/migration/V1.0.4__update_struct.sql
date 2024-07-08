-- 考试配置表
ALTER TABLE `exam_config` MODIFY COLUMN `test_state` tinyint(2) DEFAULT 1 COMMENT '状态，-1-生成失败，1-生成中，2-待发布，3-已发布';