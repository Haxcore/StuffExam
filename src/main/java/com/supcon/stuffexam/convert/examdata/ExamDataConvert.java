package com.supcon.stuffexam.convert.examdata;

import com.supcon.stuffexam.entity.ExamData;
import com.supcon.stuffexam.dto.examdata.*;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * <p>
 * 考试数据表转换器
 * </p>
 *
 * @author qyf
 * @version 1.0.0
 * @date 2024-05-12
 */
@Mapper
public interface ExamDataConvert {

    ExamDataConvert INSTANCE = Mappers.getMapper(ExamDataConvert.class);

    ExamData convert(ExamDataCreateReq examDataCreateReq);

    ExamData convert(ExamDataUpdateReq examDataUpdateReq);

    ExamDataResp convert(ExamData examData);
}