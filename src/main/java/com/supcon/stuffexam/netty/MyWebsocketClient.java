package com.supcon.stuffexam.netty;


import com.supcon.stuffexam.config.StuffExamYmlConfig;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.codec.http.DefaultHttpHeaders;
import io.netty.handler.codec.http.HttpClientCodec;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import io.netty.handler.codec.http.websocketx.WebSocketClientHandshakerFactory;
import io.netty.handler.codec.http.websocketx.WebSocketClientProtocolHandler;
import io.netty.handler.codec.http.websocketx.WebSocketVersion;
import io.netty.handler.stream.ChunkedWriteHandler;
import io.netty.handler.timeout.IdleState;
import io.netty.handler.timeout.IdleStateEvent;
import io.netty.handler.timeout.IdleStateHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
public class MyWebsocketClient implements InitializingBean, DisposableBean, IWSMessageHandler {

    private static final CountDownLatch LATCH = new CountDownLatch(1);

    private Channel channel;

    private StuffExamYmlConfig stuffExamYmlConfig;

    // 对于心跳导致的断开连接不需要重启
    private ChannelInActiveTypeEnum channelInActiveTypeEnum = ChannelInActiveTypeEnum.SERVER_ERROR;

    private Executor supExecutor;

    private EventLoopGroup group;

    @Autowired
    public void setStuffExamYmlConfig(StuffExamYmlConfig stuffExamYmlConfig) {
        this.stuffExamYmlConfig = stuffExamYmlConfig;
    }

    @Autowired
    public void setSupExecutor(Executor supExecutor) {
        this.supExecutor = supExecutor;
    }

    @Override
    public void startListening() {
        supExecutor.execute(() -> {
            while (!channelActive()) {
                try {
                    final URI uri = new URI(stuffExamYmlConfig.getAlgWSUri());

                    group = new NioEventLoopGroup();
                    Bootstrap boot = new Bootstrap();
                    boot.option(ChannelOption.SO_KEEPALIVE, true)
                        .option(ChannelOption.TCP_NODELAY, true)
                        .group(group)
                        .channel(NioSocketChannel.class)
                        .handler(new ChannelInitializer<SocketChannel>() {
                            @Override
                            protected void initChannel(SocketChannel socketChannel) throws Exception {
                                ChannelPipeline pipeline = socketChannel.pipeline();
                                pipeline.addLast(new HttpClientCodec())
                                    .addLast(new ChunkedWriteHandler())
                                    .addLast(new HttpObjectAggregator(64 * 1024))
                                    .addLast(new WebSocketClientProtocolHandler(
                                        WebSocketClientHandshakerFactory.newHandshaker(uri, WebSocketVersion.V13, null, false, new DefaultHttpHeaders())))
                                    .addLast(new IdleStateHandler(stuffExamYmlConfig.getShutdownAfterSeconds().intValue(), 0, 0))
                                    .addLast(new HeartbeatHandler())
                                    .addLast(new WebsocketClientHandler());
                            }
                        });
                    final ChannelFuture channelFuture = boot.connect(uri.getHost(), uri.getPort()).sync();

                    channel = channelFuture.channel();
                } catch (Exception e) {
                    kill();
                    log.error("建立WS连接失败，", e);
                }

                if (channelActive() || Boolean.FALSE.equals(stuffExamYmlConfig.getEnableRetryWS())) {
                    break;
                }
                log.error("与算法方建立WS连接失败，正在重试");
                try {
                    Thread.sleep(10000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        });
    }

    private boolean channelActive() {
        return channel != null && channel.isActive();
    }

    private void kill() {
        if (channel != null) {
            channel.close();
            log.warn("WS连接关闭");
        }
        if (group != null) {
            group.shutdownGracefully();
        }
    }

    @Override
    public void destroy() throws Exception {
        kill();
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        startListening();
    }

    @Override
    public boolean sendMessageStr(String messageStr) throws InterruptedException, URISyntaxException {
        startListening();
        log.info("向{}发送消息：{}", stuffExamYmlConfig.getAlgWSUri(), messageStr);
        LATCH.await();
        AtomicBoolean sendResult = new AtomicBoolean(true);
        if (channelActive()) {
            TextWebSocketFrame frame = new TextWebSocketFrame(messageStr);
            channel.writeAndFlush(frame).addListener((ChannelFutureListener) channelFuture -> {
                if (channelFuture.isDone() && channelFuture.isSuccess()) {
                    log.info("WS发送成功,message:{}", messageStr);
                } else {
                    channelFuture.channel().close();
                    log.error("WS发送失败,message:{},cause:{}", messageStr, channelFuture.cause());
                    sendResult.set(false);
                }
            });
        } else {
            log.error("发送失败，message:{}", messageStr);
            sendResult.set(false);
        }
        return sendResult.get();
    }

    /**
     * 客户端读处理器
     */
    public class WebsocketClientHandler extends SimpleChannelInboundHandler<TextWebSocketFrame> {

        @Override
        protected void channelRead0(ChannelHandlerContext channelHandlerContext, TextWebSocketFrame textWebSocketFrame) throws Exception {
            final String algResStr = textWebSocketFrame.text();
            log.info("接收到来自{}的消息：{}", stuffExamYmlConfig.getAlgWSUri(), algResStr);
        }

        @Override
        public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
            if (WebSocketClientProtocolHandler.ClientHandshakeStateEvent.HANDSHAKE_COMPLETE.equals(evt)) {
                LATCH.countDown();
                log.info("channelId：{}握手完成", ctx.channel().id().asShortText());
            }
            super.userEventTriggered(ctx, evt);
        }

        @Override
        public void channelInactive(ChannelHandlerContext ctx) throws Exception {
            log.error("websocket channel inactive, ctx:{}", ctx);
            super.channelInactive(ctx);
            if (ChannelInActiveTypeEnum.SERVER_ERROR.equals(channelInActiveTypeEnum)) {
                startListening();
            }
        }
    }

    /**
     * 心跳检测
     */
    public class HeartbeatHandler extends ChannelDuplexHandler {

        @Override
        public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
            if (evt instanceof IdleStateEvent) {
                final IdleStateEvent idleStateEvent = (IdleStateEvent) evt;
                final IdleState idleState = idleStateEvent.state();

                if (IdleState.READER_IDLE.equals(idleState)) {
                    log.error("超过{}秒没有数据接收，关闭连接", stuffExamYmlConfig.getShutdownAfterSeconds());
                    channelInActiveTypeEnum = ChannelInActiveTypeEnum.HEARTBEAT_ERROR;
                    ctx.channel().close();
                }
            } else {
                super.userEventTriggered(ctx, evt);
            }
        }
    }

    /**
     * channel断开原因
     */
    public enum ChannelInActiveTypeEnum {
        SERVER_ERROR,
        HEARTBEAT_ERROR
    }
}
