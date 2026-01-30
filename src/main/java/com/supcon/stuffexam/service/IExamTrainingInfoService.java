package com.supcon.stuffexam.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.supcon.stuffexam.dto.examtraininginfo.ExamTrainingInfoCreateReq;
import com.supcon.stuffexam.dto.examtraininginfo.ExamTrainingInfoResp;
import com.supcon.stuffexam.dto.examtraininginfo.ExamTrainingInfoUpdateReq;
import com.supcon.stuffexam.entity.ExamTrainingInfo;
import com.supcon.system.base.entity.basic.IBasicService;
import com.supcon.systemcommon.entity.SupRequestBody;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.ResponseEntity;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * 考试培训信息表
 * @author lijiaxin
 * @date 2026/01/09
 */
public interface IExamTrainingInfoService extends IBasicService<ExamTrainingInfo> {

    /**
     * 获取
     *
     * @param id 对象ID
     * @return 对象响应实体
     * @author lijiaxin
     * @date 2026/01/09
     */
    ExamTrainingInfoResp getObj(Long id);

    /**
     * 保存
     *
     * @param examTrainingInfoCreateReq 对象创建实体
     * @return 对象ID
     * @author lijiaxin
     * @date 2026/01/09
     */
    Long saveObj(ExamTrainingInfoCreateReq examTrainingInfoCreateReq);

    /**
     * 更新
     *
     * @param examTrainingInfoUpdateReq 对象更新实体
     * @return 更新是否成功
     * @author lijiaxin
     * @date 2026/01/09
     */
    boolean updateObj(ExamTrainingInfoUpdateReq examTrainingInfoUpdateReq);

    /**
     * 批量删除
     *
     * @param ids 对象ID集合
     * @return 批量删除时是否成功
     * @author lijiaxin
     * @date 2026/01/09
     */
    boolean removeObjs(List<Long> ids);

    /**
     * 根据id查询培训信息
     * @param id
     * @return
     */
    ExamTrainingInfoResp queryById(Long id);

    /**
     * 导出培训信息
     * @param id 培训信息id
     */
    void exportTrainingInfo(Long id, HttpServletRequest httpServletRequest, HttpServletResponse response) throws IOException;
}
