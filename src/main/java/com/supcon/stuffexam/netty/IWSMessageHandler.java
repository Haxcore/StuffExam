package com.supcon.stuffexam.netty;

import java.net.URISyntaxException;

/**
 * websocket消息处理器
 */
public interface IWSMessageHandler {

    /**
     * 发送消息
     * @param messageStr
     * @return
     */
    boolean sendMessageStr(String messageStr) throws InterruptedException, URISyntaxException;

    /**
     * 初始化客户端
     * 开始监听算法结果
     * @return
     */
    void startListening();

}
