package com.guo.easychat.service.impl;

import com.guo.easychat.constant.MQConstants;
import com.guo.easychat.entity.Message;
import com.guo.easychat.service.MessageQueueService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 消息队列服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MessageQueueServiceImpl implements MessageQueueService {

    private final RocketMQTemplate rocketMQTemplate;

    @Override
    public void asyncSaveMessage(Message message) {
        try {
            String destination = MQConstants.TOPIC_MESSAGE + ":" + MQConstants.TAG_SAVE_MESSAGE;
            rocketMQTemplate.asyncSend(destination,
                    MessageBuilder.withPayload(message).build(),
                    new org.apache.rocketmq.client.producer.SendCallback() {
                        @Override
                        public void onSuccess(org.apache.rocketmq.client.producer.SendResult sendResult) {
                            log.debug("异步保存消息成功: messageId={}, mqMsgId={}",
                                    message.getId(), sendResult.getMsgId());
                        }

                        @Override
                        public void onException(Throwable e) {
                            log.error("异步保存消息失败: messageId={}", message.getId(), e);
                        }
                    });
        } catch (Exception e) {
            log.error("发送异步保存消息到MQ失败", e);
        }
    }

    @Override
    public void asyncUpdateConversation(Long conversationId, Long messageId) {
        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("conversationId", conversationId);
            payload.put("messageId", messageId);

            String destination = MQConstants.TOPIC_CONVERSATION + ":" + MQConstants.TAG_UPDATE_CONVERSATION;
            rocketMQTemplate.asyncSend(destination,
                    MessageBuilder.withPayload(payload).build(),
                    new org.apache.rocketmq.client.producer.SendCallback() {
                        @Override
                        public void onSuccess(org.apache.rocketmq.client.producer.SendResult sendResult) {
                            log.debug("异步更新会话成功: conversationId={}, messageId={}",
                                    conversationId, messageId);
                        }

                        @Override
                        public void onException(Throwable e) {
                            log.error("异步更新会话失败: conversationId={}, messageId={}",
                                    conversationId, messageId, e);
                        }
                    });
        } catch (Exception e) {
            log.error("发送异步更新会话到MQ失败", e);
        }
    }

    @Override
    public void asyncUpdateUnreadCount(Long conversationId, Long userId, int increment) {
        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("conversationId", conversationId);
            payload.put("userId", userId);
            payload.put("increment", increment);

            String destination = MQConstants.TOPIC_CONVERSATION + ":" + MQConstants.TAG_UPDATE_UNREAD;
            rocketMQTemplate.asyncSend(destination,
                    MessageBuilder.withPayload(payload).build(),
                    new org.apache.rocketmq.client.producer.SendCallback() {
                        @Override
                        public void onSuccess(org.apache.rocketmq.client.producer.SendResult sendResult) {
                            log.debug("异步更新未读数成功: conversationId={}, userId={}, increment={}",
                                    conversationId, userId, increment);
                        }

                        @Override
                        public void onException(Throwable e) {
                            log.error("异步更新未读数失败: conversationId={}, userId={}, increment={}",
                                    conversationId, userId, increment, e);
                        }
                    });
        } catch (Exception e) {
            log.error("发送异步更新未读数到MQ失败", e);
        }
    }
}
