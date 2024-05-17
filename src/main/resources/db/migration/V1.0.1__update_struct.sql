-- 考试配置表
ALTER TABLE `exam_config` ADD COLUMN `exam_type` tinyint(2) DEFAULT 1 COMMENT '1-知识考试，2-操作考试' AFTER `exam_name`;
ALTER TABLE `exam_config` ADD COLUMN `dt_flow_id` VARCHAR (255) DEFAULT NULL COMMENT '操作对象，流程图' AFTER `exam_type`;

-- 考试数据表
ALTER TABLE `exam_data` ADD COLUMN `exam_type` tinyint(2) DEFAULT 1 COMMENT '1-知识考试，2-操作考试' AFTER `id`;
ALTER TABLE `exam_data` ADD COLUMN `fault_name` VARCHAR (255) DEFAULT NULL COMMENT '故障名' AFTER `score`;

-- 故障表
CREATE TABLE IF NOT EXISTS `fault_data` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `exam_config_id` BIGINT(20) DEFAULT NULL COMMENT '考试配置表id',
    `fault_info` VARCHAR (1024) DEFAULT NULL COMMENT '故障数据',
    `is_show_help` TINYINT(1) DEFAULT 0 COMMENT '是否显示帮助，0-不展示，1-展示',
    `time_limit` SMALLINT DEFAULT 60 COMMENT '考试限时（min）',
    `score_weight` decimal(10,4) DEFAULT 25 COMMENT '分值权重',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建者',
    `update_by` VARCHAR(64) DEFAULT NULL COMMENT '修改者',
    PRIMARY KEY (`id`) USING BTREE
    ) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8 COMMENT='故障表';

-- 故障用户测验数据表
CREATE TABLE IF NOT EXISTS `fault_exam_data` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `test_man` VARCHAR(255) NOT NULL COMMENT '考试人',
    `fault_data_id` BIGINT(20) DEFAULT NULL COMMENT '故障表id',
    `score` decimal(10,4) DEFAULT 0 COMMENT '最后一次考试分数',
    `answer_id` VARCHAR(255) DEFAULT NULL COMMENT '最后一次答题的answerid',
    `is_pass` TINYINT(2) DEFAULT 0 COMMENT '是否通过，0-未通过，1-通过',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建者',
    `update_by` VARCHAR(64) DEFAULT NULL COMMENT '修改者',
    PRIMARY KEY (`id`) USING BTREE
    ) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8 COMMENT='故障用户测验数据表';