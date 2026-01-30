-- 考试数据表
ALTER TABLE `exam_data` ADD COLUMN `start_time` datetime DEFAULT NULL COMMENT '开始时间' AFTER `answer`;
ALTER TABLE `exam_data` ADD COLUMN `end_time` datetime DEFAULT NULL COMMENT '结束时间' AFTER `start_time`;