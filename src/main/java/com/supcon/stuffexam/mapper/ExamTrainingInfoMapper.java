package com.supcon.stuffexam.mapper;

import com.supcon.stuffexam.entity.ExamTrainingInfo;
import com.supcon.system.base.entity.basic.IBaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ExamTrainingInfoMapper extends IBaseMapper<ExamTrainingInfo> {

    ExamTrainingInfo queryByExamId(Long examId);
}
