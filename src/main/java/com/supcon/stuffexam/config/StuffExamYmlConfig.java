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

    @Value(value = "${stuff-exam-app.alg.url.get-task-status.path}")
    private String getTaskStatusUrl;

    @Value(value = "${stuff-exam-app.alg.page-auth-timeout-milliseconds:30000}")
    private Integer algPageAuthTimeoutMilliseconds;

    @Value(value = "${stuff-exam-app.alg.timeout-seconds:1000}")
    private Integer algTimeoutSeconds;

    @Value(value = "${stuff-exam-app.auth.enable:false}")
    private Boolean isEnableAuth;

    @Value(value = "${stuff-exam-app.is-use-test-object:true}")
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
//
//    @Value(value = "${stuff-exam-app.DT.url.admin-token.path}")
//    private String adminTokenUrl;
//
//    @Value(value = "${stuff-exam-app.DT.url.admin-token.default-value}")
//    private String adminTokenDefaultValue;

    @Value(value = "${stuff-exam-app.DT.url.query-exam-result.path}")
    private String queryExamResult;

//    @Value(value = "#{${stuff-exam-app.DT.url.query-exam-result.cus-args}}")
//    private Map<String, Object> queryExamResultArgsDTO;

    @Value(value = "${stuff-exam-app.DT.url.publish-fault-url.path}")
    private String publishFaultUrl;

//    @Value(value = "#{${stuff-exam-app.DT.url.publish-fault-url.cus-args}}")
//    private Map<String, Object> publishFaultArgsDTO;

//    @Value(value = "${stuff-exam-app.DT.url.config-student-station-ip-url.path}")
//    private String configStudentStationIpUrl;
//
//    @Value(value = "#{${stuff-exam-app.DT.url.config-student-station-ip-url.cus-args}}")
//    private Map<String, Object> configStudentStationIpArgsDTO;

    @Value(value = "${stuff-exam-app.DT.url.query-step-detail}")
    private String queryStepDetail;

    @Value(value = "${stuff-exam-app.alg.url.get-mark-url}")
    private String getMarkUrl;

    @Value(value = "${stuff-exam-app.cus-delay.cus-mill-time:1000}")
    private Integer cusMillTime;

    @Value(value = "${stuff-exam-app.cus-delay.cus-try-count:30}")
    private Integer cusTryCount;

    @Value(value = "${stuff-exam-app.use-fake:true}")
    private Boolean useFake;

    @Value(value = "${stuff-exam-app.alg.ws.uri:ws://127.0.0.1:31234/supWs}")
    private String algWSUri;

    @Value(value = "${stuff-exam-app.alg.ws.shutdown-after-seconds:30000}")
    private Long shutdownAfterSeconds;

    @Value(value = "${stuff-exam-app.alg.ws.enable-retry:true}")
    private Boolean enableRetryWS;

    @Value(value = "${stuff-exam-app.DT.url.change-to-OTS-exam}")
    private String changeExam;

    @Value(value = "${stuff-exam-app.DT.url.sync-Employee-OTS}")
    private String syncOTSUser;
    @Value(value = "${stuff-exam-app.DT.url.sync-Role-OTS}")
    private String syncTPTGroup;

    @Value(value = "${stuff-exam-app.alg.url.analyze-mistakes}")
    private String analyzeMistakes;

    @Value(value = "${stuff-exam-app.alg.url.get-analysis-status}")
    private String getAnalysisStatus;

    @Value(value = "${stuff-exam-app.DT.url.OTS-exam-score}")
    private String OTSExamScore;
}
