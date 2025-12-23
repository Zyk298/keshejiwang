package com.guo.easychat.mq;

import com.guo.easychat.constant.MQConstants;
import com.guo.easychat.mapper.ConversationMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 会话更新消费者
 */
@Slf4j
@Component
@RequiredArgsConstructor
@RocketMQMessageListener(topic = MQConstants.TOPIC_CONVERSATION, consumerGroup = MQConstants.CONSUMER_GROUP
        + "-conversation", selectorExpression = MQConstants.TAG_UPDATE_CONVERSATION)
public class ConversationUpdateConsumer implements RocketMQListener<Map<String, Object>> {

    private final ConversationMapper conversationMapper;

    @Override
    public void onMessage(Map<String, Object> message) {
        try {
            Long conversationId = Long.parseLong(message.get("conversationId").toString());
            Long messageId = Long.parseLong(message.get("messageId").toString());

            log.info("消费更新会话: conversationId={}, messageId={}", conversationId, messageId);

            // 更新会话最后消息
            conversationMapper.updateLastMessage(conversationId, messageId, LocalDateTime.now());

            log.info("更新会话成功: conversationId={}", conversationId);
        } catch (Exception e) {
            log.error("更新会话失败", e);
        }
    }
}
