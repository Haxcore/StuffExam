-- 考试培训信息表
CREATE TABLE IF NOT EXISTS `exam_training_info` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `exam_id` BIGINT(20) NOT NULL COMMENT '考试id',
    `training_object` VARCHAR(1024) DEFAULT NULL COMMENT '培训对象',
    `training_time` VARCHAR(64) DEFAULT NULL COMMENT '培训时间',
    `training_content` VARCHAR(1024) DEFAULT NULL COMMENT '培训内容',
    `training_number` INT DEFAULT 0 COMMENT '培训人数',
    `training_place` VARCHAR(1024) DEFAULT NULL COMMENT '培训地点',
    `teacher` VARCHAR(1024) DEFAULT NULL COMMENT '培训教师',
    `training_situation` TEXT DEFAULT NULL COMMENT '培训情况',
    `del_flag` tinyint(2) DEFAULT 0 COMMENT '逻辑删除标志位',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建者',
    `update_by` VARCHAR(64) DEFAULT NULL COMMENT '修改者',
    PRIMARY KEY (`id`) USING BTREE
    ) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8 COMMENT='考试培训信息表';

-- 考试配置表
ALTER TABLE `exam_config` ADD COLUMN `examinee` TEXT DEFAULT NULL COMMENT '考试人员' AFTER `time_limit`;
ALTER TABLE `exam_config` ADD COLUMN `source_type` tinyint(2) DEFAULT 0 COMMENT '文件来源，0-知识库，1-本地' AFTER `question_types`;