package com.supcon.stuffexam.convert.examconfig;

import com.supcon.stuffexam.entity.ExamConfig;
import com.supcon.stuffexam.dto.examconfig.*;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * <p>
 * 考试配置表转换器
 * </p>
 *
 * @author qyf
 * @version 1.0.0
 * @date 2024-05-11
 */
@Mapper
public interface ExamConfigConvert {

    ExamConfigConvert INSTANCE = Mappers.getMapper(ExamConfigConvert.class);

    ExamConfig convert(ExamConfigCreateReq examConfigCreateReq);

    ExamConfig convert(ExamConfigUpdateReq examConfigUpdateReq);

    ExamConfig convert(ExamConfigResp examConfigResp);

    ExamConfigResp convert(ExamConfig examConfig);

    ExamConfigRespExamDataResp convertExamConfigExamDataResp(ExamConfigResp examConfigResp);

    ExamConfig convert(ExamConfigOperateCreateReq examConfigOperateCreateReq);

    ExamConfig convert(ExamConfigOperateUpdateReq examConfigOperateUpdateReq);
}