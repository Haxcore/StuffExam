package com.supcon.stuffexam.netty;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.net.URISyntaxException;

@Configuration
public class MyClientConfiguration {


    @Bean
    @ConditionalOnMissingBean
    public IWSMessageHandler wsMessageHandler(){
        return new EmptyClient();
    }

    public static class EmptyClient implements IWSMessageHandler{

        @Override
        public boolean sendMessageStr(String messageStr) throws InterruptedException, URISyntaxException {
            return false;
        }

        @Override
        public void startListening() {
        }
    }

}
