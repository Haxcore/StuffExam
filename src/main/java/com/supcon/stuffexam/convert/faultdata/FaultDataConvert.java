package com.supcon.stuffexam.convert.faultdata;

import com.supcon.stuffexam.entity.FaultData;
import com.supcon.stuffexam.dto.faultdata.*;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * <p>
 * 故障表转换器
 * </p>
 *
 * @author qyf
 * @version 1.0.0
 * @date 2024-05-15
 */
@Mapper
public interface FaultDataConvert {

    FaultDataConvert INSTANCE = Mappers.getMapper(FaultDataConvert.class);

    FaultData convert(FaultDataCreateReq faultDataCreateReq);

    FaultData convert(FaultDataUpdateReq faultDataUpdateReq);

    FaultDataResp convert(FaultData faultData);
}