package com.supcon.stuffexam.entity;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.supcon.system.base.entity.BasicUserEntity;
import com.supcon.validatecomponentchecker.common.annotations.colvalcheck.UniqueCV;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;

/**
 * <p>
 * 考试配置表
 * </p>
 *
 * @author qyf
 * @version 1.0.0
 * @date 2024-05-11
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("exam_config")
@ApiModel(value = "考试配置表-数据库基础实体", description = "考试配置表")
public class ExamConfig extends BasicUserEntity<String, Long> {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "考试名称", example = "考试名称", required = true)
    @UniqueCV(message = "stuff-exam.examName")
    private String examName;

    @ApiModelProperty(value = "考试类型", example = "1")
    private Integer examType;

    @ApiModelProperty(value = "操作对象，流程图", example = "操作对象，流程图")
    private String dtFlowId;

    @ApiModelProperty(value = "题型", example = "题型")
    private String questionTypes;

    @ApiModelProperty(value = "文件来源，0-知识库，1-本地")
    private Integer sourceType;

    @ApiModelProperty(value = "上传文件列表", example = "上传文件列表")
    private String fileList;

    @ApiModelProperty(value = "合格分数")
    private BigDecimal passMark;

    @ApiModelProperty(value = "考试限时（min）")
    private Integer timeLimit;

    @ApiModelProperty(value = "考试人员")
    private String examinee;

    @ApiModelProperty(value = "考试对象", example = "考试对象")
    private String testObjects;

    @ApiModelProperty(value = "状态，-1-生成失败，1-生成中，2-待发布，3-已发布")
    private Integer testState;

    @ApiModelProperty(value = "算法试题生成失败原因")
    private String algFailReason;

    @ApiModelProperty(value = "算法返回结果")
    private String algResult;

    @ApiModelProperty(value = "算法返回结果")
    private String algTaskId;

    @ApiModelProperty(value = "OTS考试id")
    private String otsExamId;

    @ApiModelProperty(value = "OTS考试配置是否有更新")
    private Integer hasUpdate;

    @ApiModelProperty(value = "逻辑删除标志位")
    @TableLogic
    private Integer delFlag;

    /**
     * 把入参中字段不为空的值覆盖到自己这边,同时判断考试配置是否有更新（题目更新在regenerate方法中）
     */
    public ExamConfig toExamConfig(ExamConfig examConfig) {

        boolean hasUpdate = false;
        if(StringUtils.isBlank(this.getExamName()) && StringUtils.isNotBlank(examConfig.getExamName()) ||
            StringUtils.isNotBlank(this.getExamName()) && StringUtils.isBlank(examConfig.getExamName()) ||
            StringUtils.isNotBlank(this.getExamName()) && StringUtils.isNotBlank(examConfig.getExamName()) &&
            !this.getExamName().equals(examConfig.getExamName())){
            hasUpdate = true;
        }

        if(!hasUpdate){
            if( StringUtils.isBlank(this.getQuestionTypes()) && StringUtils.isNotBlank(examConfig.getQuestionTypes()) ||
                StringUtils.isNotBlank(this.getQuestionTypes()) && StringUtils.isBlank(examConfig.getQuestionTypes()) ||
                StringUtils.isNotBlank(this.getQuestionTypes()) && StringUtils.isNotBlank(examConfig.getQuestionTypes()) &&
                    !this.getQuestionTypes().equals(examConfig.getQuestionTypes())){
                hasUpdate = true;
            }
        }

        if(!hasUpdate){
            if(this.getPassMark() == null && examConfig.getPassMark() != null ||
                this.getPassMark() != null && examConfig.getPassMark() == null ||
                this.getPassMark() != null && this.getPassMark().compareTo(examConfig.getPassMark()) != 0){
                hasUpdate = true;
            }
        }

        if(!hasUpdate){
            if( this.getTimeLimit() == null && examConfig.getTimeLimit() != null ||
                this.getTimeLimit() != null && examConfig.getTimeLimit() == null ||
                this.getTimeLimit() != null && this.getTimeLimit().compareTo(examConfig.getTimeLimit()) != 0){
                hasUpdate = true;
            }
        }

        if (!hasUpdate) {
            if( StringUtils.isBlank(this.getExaminee()) && StringUtils.isNotBlank(examConfig.getExaminee()) ||
                StringUtils.isNotBlank(this.getExaminee()) && StringUtils.isBlank(examConfig.getExaminee()) ||
                StringUtils.isNotBlank(this.getExaminee()) && StringUtils.isNotBlank(examConfig.getExaminee()) &&
                    !this.getExaminee().equals(examConfig.getExaminee())) {
                hasUpdate = true;
            }
        }

        if(!hasUpdate){
            if( StringUtils.isBlank(this.getTestObjects()) && StringUtils.isNotBlank(examConfig.getTestObjects()) ||
                StringUtils.isNotBlank(this.getTestObjects()) && StringUtils.isBlank(examConfig.getTestObjects()) ||
                StringUtils.isNotBlank(this.getTestObjects()) && StringUtils.isNotBlank(examConfig.getTestObjects()) &&
                    !this.getTestObjects().equals(examConfig.getTestObjects())){
                hasUpdate = true;
            }
        }

        if(hasUpdate){
            this.setHasUpdate(1);
        }

        if (CharSequenceUtil.isNotBlank(examConfig.getExamName())) {
            this.setExamName(examConfig.getExamName());
        }
        if (CharSequenceUtil.isNotBlank(examConfig.getQuestionTypes())) {
            this.setQuestionTypes(examConfig.getQuestionTypes());
        }
        if (ObjectUtil.isNotNull(examConfig.getSourceType())) {
            this.setSourceType(examConfig.getSourceType());
        }
        if (CharSequenceUtil.isNotBlank(examConfig.getFileList())) {
            this.setFileList(examConfig.getFileList());
        }
        if (ObjectUtil.isNotNull(examConfig.getPassMark())) {
            this.setPassMark(examConfig.getPassMark());
        }
        if (ObjectUtil.isNotNull(examConfig.getTimeLimit())) {
            this.setTimeLimit(examConfig.getTimeLimit());
        }
        if (CharSequenceUtil.isNotBlank(examConfig.getExaminee())) {
            this.setExaminee(examConfig.getExaminee());
        }
        if (CharSequenceUtil.isNotBlank(examConfig.getTestObjects())) {
            this.setTestObjects(examConfig.getTestObjects());
        }
        return this;
    }


    //判断主观题是否有更新
    public boolean judgeSubtiveQuestionChange(int index,JSONObject newQuestionObj){
        boolean ret = false;
        JSONArray questionArray = JSONObject.parseObject(this.getAlgResult()).getJSONArray("data");
        // 理论上，新题目会替换掉旧题目，因此需要判断是否真相等
        JSONObject currentQuestionObj = questionArray.getJSONObject(index);
        JSONArray curentAnswerArr = currentQuestionObj.getJSONArray("answer");
        //答案
        String curentAnswer = "";
        if(curentAnswerArr != null && !curentAnswerArr.isEmpty()){
            curentAnswer = curentAnswerArr.getString(0);
        }
        //解析
        String currentExplain = currentQuestionObj.getString("explain");
        //答案
        String currentQuestion = currentQuestionObj.getString("question");

        //新题目答案
        String newAnswer = "";
        JSONArray newAnswerArr = newQuestionObj.getJSONArray("answer");
        if(newAnswerArr != null && !newAnswerArr.isEmpty()){
            newAnswer = newAnswerArr.getString(0);
        }
        //新题目解析
        String newExplain = newQuestionObj.getString("explain");
        //新题目答案
        String newQuestion = newQuestionObj.getString("question");

//        System.out.println("curentAnswer:"+curentAnswer+",currentExplain:"+currentExplain+",currentQuestion:"+currentQuestion);
//        System.out.println("newAnswer:"+newAnswer+",newExplain:"+newExplain+",newQuestion:"+newQuestion);

        ret = curentAnswer.equals(newAnswer) && currentExplain.equals(newExplain) && currentQuestion.equals(newQuestion);
        System.out.println("ret :"+ret);

        return ret ;
    }





}