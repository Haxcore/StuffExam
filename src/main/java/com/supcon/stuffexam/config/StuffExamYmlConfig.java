package com.supcon.stuffexam.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * yml配置
 */
@Data
@Component
@RefreshScope
public class StuffExamYmlConfig {

    @Value(value = "${stuff-exam-app.file.file-limit:3}")
    private Integer fileLimit;

    @Value(value = "#{'${stuff-exam-app.file.valid-file-type:.pdf,.txt,.docx,.doc}'.split(',')}")
    private List<String> validFileType;

    @Value(value = "${stuff-exam-app.alg.user-id:admin}")
    private String userId;

    @Value(value = "${stuff-exam-app.alg.url.upload-files}")
    private String uploadFilesUrl;

    @Value(value = "${stuff-exam-app.alg.url.get-exam-paper}")
    private String getExamPaperUrl;

    @Value(value = "${stuff-exam-app.auth.enable:true}")
    private Boolean isEnableAuth;

    @Value(value = "${stuff-exam-app.is-use-test-object:false}")
    private Boolean isUseTestObject;

    @Value(value = "${stuff-exam-app.DT.project-name}")
    private String projectName;

    @Value(value = "${stuff-exam-app.DT.km}")
    private String km;

    @Value(value = "${stuff-exam-app.DT.url.cloud-query-OTS-diagnose}")
    private String cloudQueryOTSDiagnoseUrl;

    @Value(value = "${stuff-exam-app.DT.url.api-pics-type}")
    private String apiPicsTypeUrl;

    @Value(value = "${stuff-exam-app.DT.pass-mask:60}")
    private BigDecimal dtPassMask;

    @Value(value = "${stuff-exam-app.DT.url.dashboard-flowchart}")
    private String dashboardFlowchart;

    @Value(value = "${stuff-exam-app.DT.url.start-exam.path}")
    private String startExamUrl;

    @Value(value = "#{${stuff-exam-app.DT.url.start-exam.cus-args}}")
    private Map<String, Object> startExamArgsDTO;

    @Value(value = "${stuff-exam-app.DT.url.admin-token}")
    private String adminTokenUrl;

    @Value(value = "${stuff-exam-app.DT.url.query-exam-result.path}")
    private String queryExamResult;


}
