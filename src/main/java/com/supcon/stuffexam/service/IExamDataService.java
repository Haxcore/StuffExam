package com.supcon.stuffexam.service;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.supcon.stuffexam.dto.examconfig.ExamConfigRespExamDataResp;
import com.supcon.stuffexam.dto.examdata.ExamDataCreateReq;
import com.supcon.stuffexam.dto.examdata.ExamDataResp;
import com.supcon.stuffexam.dto.examdata.ExamDataUpdateReq;
import com.supcon.stuffexam.entity.ExamConfig;
import com.supcon.stuffexam.entity.ExamData;
import com.supcon.system.base.entity.basic.IBasicService;
import com.supcon.systemcommon.entity.SupRequestBody;
import com.supcon.systemmanagerapi.dto.LoginInfoUserDTO;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 考试数据表 服务类
 * </p>
 *
 * @author qyf
 * @version 1.0.0
 * @date 2024-05-12
 */
public interface IExamDataService extends IBasicService<ExamData> {

    /**
     * 获取
     *
     * @param id 对象ID
     * @return 对象响应实体
     * @author qyf
     * @date 2024-05-12
     */
    ExamDataResp getObj(Long id);

    /**
     * 用于知识型考试保存
     *
     * @param examDataCreateReq 对象创建实体
     * @return 对象ID
     * @author qyf
     * @date 2024-05-12
     */
    Long saveObj(ExamDataCreateReq examDataCreateReq, LoginInfoUserDTO loginInfoUserDTO, HttpServletRequest httpServletRequest);

    /**
     * 查询用户开始某个考试的时间
     * @param examConfigId
     * @return
     */
    LocalDateTime queryUserStartExamTime(String username, Long examConfigId);

    /**
     * 开始考试
     *
     * @return 对象ID
     * @author qyf
     * @date 2024-07-15
     */
    Boolean startExam(Long examConfigId, LoginInfoUserDTO loginInfoUserDTO);

    /**
     * 操作型考试计算总分
     * @return
     */
    Long calcOperateTotal(Long examConfigId, LoginInfoUserDTO loginInfoUserDTO);

    /**
     * 用于操作型考试保存
     *
     * @return 对象ID
     * @author qyf
     * @date 2024-05-12
     */
    Long operateSaveObj(ExamConfig examConfig, ExamData examData, LoginInfoUserDTO loginInfoUserDTO);

    /**
     * 更新
     *
     * @param examDataUpdateReq 对象更新实体
     * @return 更新是否成功
     * @author qyf
     * @date 2024-05-12
     */
    boolean updateObj(ExamDataUpdateReq examDataUpdateReq);


    /**
     * 批量删除
     *
     * @param ids 对象ID集合
     * @return 批量删除时是否成功
     * @author qyf
     * @date 2024-05-12
     */
    boolean removeObjs(List<Long> ids);

    /**
     * 考试数据分页查询
     * @param body
     * @return
     */
    Page<ExamDataResp> queryPage(SupRequestBody<Map<String, String>> body, LoginInfoUserDTO loginInfoUserDTO) throws Exception;

    /**
     * 查看考试答案
     * @param id
     * @param loginInfoUserDTO
     */
    ExamConfigRespExamDataResp pageExamAnswer(Long id, LoginInfoUserDTO loginInfoUserDTO);

    /**
     * 考试错题分析
     */
    JSONArray analyzeMistakes(JSONObject jsonObject, HttpServletRequest httpServletRequest);

    /**
     * 错题分析状态
     */
    String getAnalysisStatus(List<String> taskIds, HttpServletRequest httpServletRequest);
}
