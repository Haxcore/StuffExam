package com.supcon.stuffexam.convert.faultexamdata;

import com.supcon.stuffexam.entity.FaultExamData;
import com.supcon.stuffexam.dto.faultexamdata.*;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * <p>
 * 故障用户测验数据表转换器
 * </p>
 *
 * @author qyf
 * @version 1.0.0
 * @date 2024-05-15
 */
@Mapper
public interface FaultExamDataConvert {

    FaultExamDataConvert INSTANCE = Mappers.getMapper(FaultExamDataConvert.class);

    FaultExamData convert(FaultExamDataCreateReq faultExamDataCreateReq);

    FaultExamData convert(FaultExamDataUpdateReq faultExamDataUpdateReq);

    FaultExamDataResp convert(FaultExamData faultExamData);
}