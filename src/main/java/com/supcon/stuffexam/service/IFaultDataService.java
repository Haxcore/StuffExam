package com.supcon.stuffexam.service;

import com.supcon.stuffexam.dto.dt.ApiPicsTypeInfoDTO;
import com.supcon.stuffexam.dto.dt.FaultInfoDTO;
import com.supcon.stuffexam.dto.faultdata.FaultDataCreateReq;
import com.supcon.stuffexam.dto.faultdata.FaultDataResp;
import com.supcon.stuffexam.dto.faultdata.FaultDataUpdateReq;
import com.supcon.stuffexam.entity.FaultData;
import com.supcon.system.base.entity.basic.IBasicService;

import java.util.List;

/**
 * <p>
 * 故障表 服务类
 * </p>
 *
 * @author qyf
 * @version 1.0.0
 * @date 2024-05-15
 */
public interface IFaultDataService extends IBasicService<FaultData> {

    /**
     * 获取
     *
     * @param id 对象ID
     * @return 对象响应实体
     * @author qyf
     * @date 2024-05-15
     */
    FaultDataResp getObj(Long id);

    /**
     * 保存
     *
     * @return 对象ID
     * @author qyf
     * @date 2024-05-15
     */
    Boolean saveObjs(Long examConfigId, List<FaultDataCreateReq> faultDataCreateReqS);

    /**
     * 更新
     *
     * @param faultDataUpdateReq 对象更新实体
     * @return 更新是否成功
     * @author qyf
     * @date 2024-05-15
     */
    boolean updateObj(FaultDataUpdateReq faultDataUpdateReq);

    /**
     * 批量更新
     *
     * @return 更新是否成功
     * @author qyf
     * @date 2024-05-15
     */
    boolean updateObjs(List<FaultDataUpdateReq> faultDataUpdateReqS);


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
     * 查询故障列表
     * @return
     */
    List<FaultInfoDTO> queryFaultS();

    /**
     * 查询流程图列表
     * @return
     */
    List<ApiPicsTypeInfoDTO>  queryFlowChartS();

    /**
     * 查询
     * @return
     */
    String queryDashboardFlowchart(String flowchartId);

    /**
     * 开始考试
     * @return
     */
    String startExam(Long id);

    /**
     * 提交试卷
     * @return
     */
    String endExam(String hashId);

}
