package com.supcon.stuffexam.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.supcon.stuffexam.dto.common.IdDTO;
import com.supcon.stuffexam.dto.examconfig.ExamConfigCreateReq;
import com.supcon.stuffexam.dto.examconfig.ExamConfigOperateCreateReq;
import com.supcon.stuffexam.dto.examconfig.ExamConfigOperateUpdateReq;
import com.supcon.stuffexam.dto.examconfig.ExamConfigResp;
import com.supcon.stuffexam.dto.examconfig.ExamConfigRespExamDataResp;
import com.supcon.stuffexam.dto.examconfig.ExamConfigUpdateReq;
import com.supcon.stuffexam.entity.ExamConfig;
import com.supcon.system.base.entity.basic.IBasicService;
import com.supcon.systemcommon.entity.SupRequestBody;
import com.supcon.systemmanagerapi.dto.LoginInfoDTO;
import com.supcon.systemmanagerapi.dto.LoginInfoUserDTO;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 考试配置表 服务类
 * </p>
 *
 * @author qyf
 * @version 1.0.0
 * @date 2024-05-11
 */
public interface IExamConfigService extends IBasicService<ExamConfig> {

    /**
     * 获取
     *
     * @param id 对象ID
     * @return 对象响应实体
     * @author qyf
     * @date 2024-05-11
     */
    ExamConfigResp getObj(Long id);

    /**
     * 保存
     *
     * @param examConfigCreateReq 对象创建实体
     * @return 对象ID
     * @author qyf
     * @date 2024-05-11
     */
    Long saveObj(ExamConfigCreateReq examConfigCreateReq, HttpServletRequest httpServletRequest);

    /**
     * 保存操作考试
     *
     * @return 对象ID
     * @author qyf
     * @date 2024-05-11
     */
    Long saveObj(ExamConfigOperateCreateReq examConfigOperateCreateReq);

    /**
     * 更新知识考试
     *
     * @param examConfigUpdateReq 对象更新实体
     * @return 更新是否成功
     * @author qyf
     * @date 2024-05-11
     */
    boolean updateObj(ExamConfigUpdateReq examConfigUpdateReq, HttpServletRequest httpServletRequest);

    /**
     * 更新操作考试
     *
     * @return 更新是否成功
     * @author qyf
     * @date 2024-05-11
     */
    boolean updateObj(ExamConfigOperateUpdateReq examConfigOperateUpdateReq);

    /**
     * 批量删除
     *
     * @param ids 对象ID集合
     * @return 批量删除时是否成功
     * @author qyf
     * @date 2024-05-11
     */
    boolean removeObjs(List<Long> ids,HttpServletRequest httpServletRequest);

    /**
     * 自定义分页
     * @param body
     * @return
     */
    Page<ExamConfigResp> queryPage(SupRequestBody<Map<String, String>> body) throws Exception;

    /**
     * 携带答案和解释的多功能查询分页（仅管理员）
     * @param body
     * @return
     */
    Page<ExamConfigResp> queryPageAuth(SupRequestBody<Map<String, String>> body, HttpServletRequest httpServletRequest) throws Exception;

    /**
     * 重新生成试题
     * @param idDTO
     */
    Boolean regenerate(IdDTO idDTO, HttpServletRequest httpServletRequest);

    /**
     * 查询该考生未通过考试科目
     * @return
     */
    List<ExamConfigRespExamDataResp> pageToDoExam(Integer type, LoginInfoUserDTO loginInfoUserDTO, LoginInfoDTO loginInfoDTO) throws Exception;

    /**
     * 转为OTSWeb考试
     * @return
     */
    String changeToOTSExam(SupRequestBody<Map<String, String>> body, HttpServletRequest httpServletRequest);

}
