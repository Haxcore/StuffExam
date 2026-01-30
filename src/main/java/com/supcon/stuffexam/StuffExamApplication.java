package com.supcon.stuffexam;

import com.github.xiaoymin.knife4j.spring.annotations.EnableKnife4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import springfox.documentation.swagger2.annotations.EnableSwagger2WebMvc;

@SpringBootApplication
@EnableSwagger2WebMvc
@EnableKnife4j
//@EnableAsync
public class StuffExamApplication {

    public static void main(String[] args) {
        SpringApplication.run(StuffExamApplication.class, args);
    }

}
