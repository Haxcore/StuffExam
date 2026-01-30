package com.supcon.stuffexam.convert.examtraininginfo;

import com.supcon.stuffexam.dto.examtraininginfo.*;
import com.supcon.stuffexam.entity.ExamTrainingInfo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * 考试培训转换器
 * @author lijiaxin
 * @date 2026/01/09
 */
@Mapper
public interface ExamTrainingInfoConvert {

    ExamTrainingInfoConvert INSTANCE = Mappers.getMapper(ExamTrainingInfoConvert.class);

    ExamTrainingInfo convert(ExamTrainingInfoCreateReq examTrainingInfoCreateReq);

    ExamTrainingInfo convert(ExamTrainingInfoUpdateReq examTrainingInfoupdateReq);

    ExamTrainingInfoResp convert(ExamTrainingInfo examTrainingInfo);
}
