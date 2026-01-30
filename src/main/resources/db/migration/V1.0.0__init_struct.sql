-- 考试配置表
CREATE TABLE IF NOT EXISTS `exam_config` (
                            `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
                            `exam_name` VARCHAR(255) NOT NULL COMMENT '考试名称',
                            `question_types` VARCHAR(1024) DEFAULT NULL COMMENT '题型',
                            `file_list` varchar(2048) DEFAULT NULL COMMENT '上传文件列表',
                            `pass_mark` decimal(10,4) DEFAULT 100 COMMENT '合格分数',
                            `time_limit` SMALLINT DEFAULT 60 COMMENT '考试限时（min）',
                            `test_objects` varchar(1024) DEFAULT NULL COMMENT '考试对象',
                            `test_state`  tinyint(2) DEFAULT 1 COMMENT '状态，1-生成中，2-待发布，3-已发布',
                            `alg_result` TEXT DEFAULT NULL COMMENT '算法返回结果（题目及答案）',
                            `del_flag` tinyint(2) DEFAULT 0 COMMENT '逻辑删除标志位',
                            `create_time` datetime DEFAULT NULL COMMENT '创建时间',
                            `update_time` datetime DEFAULT NULL COMMENT '更新时间',
                            `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建者',
                            `update_by` VARCHAR(64) DEFAULT NULL COMMENT '修改者',
                            PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8 COMMENT='考试配置表';

-- 考试数据表
CREATE TABLE IF NOT EXISTS `exam_data` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `test_man` VARCHAR(255) NOT NULL COMMENT '考试人',
    `exam_config_id` BIGINT(20) DEFAULT NULL COMMENT '考试配置表id',
    `test_count` SMALLINT DEFAULT 0 COMMENT '考试次数',
    `score` decimal(10,4) DEFAULT 0 COMMENT '最后一次考试分数',
    `is_pass` TINYINT(2) DEFAULT 0 COMMENT '是否通过，0-未通过，1-通过',
    `answer` TEXT DEFAULT NULL COMMENT '用户作答',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建者',
    `update_by` VARCHAR(64) DEFAULT NULL COMMENT '修改者',
    PRIMARY KEY (`id`) USING BTREE
    ) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8 COMMENT='考试数据表';