package com.supcon.stuffexam.dto.faultdata;

import io.swagger.annotations.ApiModel;
import org.springframework.beans.BeanUtils;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import com.supcon.stuffexam.entity.FaultData;

/**
 * <p>
 * 故障表
 * </p>
 *
 * @author qyf
 * @version 1.0.0
 * @date 2024-05-15
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@ApiModel(value = "故障表-数据模型", description = "故障表")
public class FaultDataDTO extends FaultData {

    private static final long serialVersionUID = 1L;


    /**
     * <p>Title:获取entity对象</p>
     * <p>Description:</p>
     * @author qyf
     * @date 2024-05-15
     * @return entity对象
     */
    public FaultData toFaultData() {
        FaultData faultData = new FaultData();
        BeanUtils.copyProperties(this, faultData);
        return faultData;
    }
}