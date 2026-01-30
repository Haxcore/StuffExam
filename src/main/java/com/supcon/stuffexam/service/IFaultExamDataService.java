package com.supcon.stuffexam.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.supcon.stuffexam.entity.FaultExamData;
import com.supcon.stuffexam.dto.faultexamdata.*;
import com.supcon.system.base.entity.basic.IBasicService;
import com.supcon.systemcommon.entity.SupRequestBody;
import com.supcon.systemmanagerapi.dto.LoginInfoUserDTO;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 故障用户测验数据表 服务类
 * </p>
 *
 * @author qyf
 * @version 1.0.0
 * @date 2024-05-15
 */
public interface IFaultExamDataService extends IBasicService<FaultExamData> {

    /**
     * 获取
     *
     * @param id 对象ID
     * @return 对象响应实体
     * @author qyf
     * @date 2024-05-15
     */
    FaultExamDataResp getObj(Long id);

    /**
     * 保存
     *
     * @return 对象ID
     * @author qyf
     * @date 2024-05-15
     */
    Long saveObj(FaultDataIdExamUUIdDTO faultDataIdExamUUIdDTO, LoginInfoUserDTO loginInfoUserDTO, HttpServletRequest httpServletRequest);

    /**
     * 更新
     *
     * @param faultExamDataUpdateReq 对象更新实体
     * @return 更新是否成功
     * @author qyf
     * @date 2024-05-15
     */
    boolean updateObj(FaultExamDataUpdateReq faultExamDataUpdateReq);


    /**
     * 批量删除
     *
     * @param ids 对象ID集合
     * @return 批量删除时是否成功
     * @author qyf
     * @date 2024-05-15
     */
    boolean removeObjs(List<Long> ids);

    /**
     * 自定义分页
     * @param body
     * @return
     */
    Page<FaultExamDataResp> queryPage(SupRequestBody<Map<String, String>> body, LoginInfoUserDTO loginInfoUserDTO) throws Exception;

    /**
     * 查看详细步骤
     * @param id
     */
    String queryExamDetail(Long id, LoginInfoUserDTO loginInfoUserDTO, HttpServletRequest httpServletRequest);

}
