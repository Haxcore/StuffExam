-- 考试配置表
ALTER TABLE `exam_config` ADD COLUMN `alg_task_id` VARCHAR (255) DEFAULT NULL COMMENT '算法异步生成题目时的uuid，用于后续查询算法生成结果' AFTER `alg_result`;