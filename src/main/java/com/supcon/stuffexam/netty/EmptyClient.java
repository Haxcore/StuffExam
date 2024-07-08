package com.supcon.stuffexam.netty;

import org.springframework.stereotype.Component;

import java.net.URISyntaxException;

@Component
public class EmptyClient implements IWSMessageHandler{
    @Override
    public boolean sendMessageStr(String messageStr) throws InterruptedException, URISyntaxException {
        return false;
    }

    @Override
    public void startListening() {
    }
}
