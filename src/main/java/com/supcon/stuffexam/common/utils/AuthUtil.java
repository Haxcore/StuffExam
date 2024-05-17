package com.supcon.stuffexam.common.utils;

import cn.hutool.core.text.CharSequenceUtil;
import com.supcon.stuffexam.common.enums.AdminTypeEnum;
import com.supcon.systemmanagerapi.dto.LoginInfoUserDTO;

/**
 * 权限工具类
 */
public class AuthUtil {
    private AuthUtil() {}

    /**
     * 检测是否需要权限过滤
     */
    public static boolean authCheck(LoginInfoUserDTO userDTO, Boolean isEnableAuth) {
        // 没有权限认证或者当前用户为超管，直接放行
        // 普通用户需要做数据过滤
        return Boolean.TRUE.equals(isEnableAuth) &&
            userDTO != null && userDTO.getType() != null &&
            !AdminTypeEnum.ROOT.getCode().equals(userDTO.getType());
    }


    /**
     * 是否有权限查看
     * @param testMan
     * @param loginInfoUserDTO
     * @return
     */
    public static boolean hasAuth(Boolean isEnableAuth, String testMan, LoginInfoUserDTO loginInfoUserDTO) {
        if (!authCheck(loginInfoUserDTO, isEnableAuth)) {
            return true;
        }
        if (CharSequenceUtil.isNotBlank(testMan) &&
            loginInfoUserDTO != null && CharSequenceUtil.isNotBlank(loginInfoUserDTO.getUsername()) &&
            !testMan.equals(loginInfoUserDTO.getUsername())) {
            return false;
        }
        return true;
    }
}
