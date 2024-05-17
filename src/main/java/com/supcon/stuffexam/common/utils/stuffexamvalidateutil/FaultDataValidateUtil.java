package com.supcon.stuffexam.common.utils.stuffexamvalidateutil;

import cn.hutool.core.text.CharSequenceUtil;
import com.supcon.stuffexam.dto.dt.FaultInfoDTO;
import com.supcon.systemcomponent.i18n.utils.SupValidationUtil;

/**
 * FaultData校验
 */
public class FaultDataValidateUtil {
    private FaultDataValidateUtil() {}

    public static boolean isFaultInfoValid(String faultInfo) {
        if (CharSequenceUtil.isNotBlank(faultInfo)) {
            try {
                final FaultInfoDTO faultInfoDTO = FaultInfoDTO.toFaultInfoDTO(faultInfo);
                return SupValidationUtil.warpValidate(faultInfoDTO).isSuccess();
            } catch (Exception e) {
                return false;
            }
        }
        return true;
    }
}
