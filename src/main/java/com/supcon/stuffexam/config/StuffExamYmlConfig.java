package com.supcon.stuffexam.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import java.util.List;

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

}
