package com.guo.easychat.mq;

import com.guo.easychat.constant.MQConstants;
import com.guo.easychat.entity.Message;
import com.guo.easychat.mapper.MessageMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

/**
 * 消息消费者
 */
@Slf4j
@Component
@RequiredArgsConstructor
@RocketMQMessageListener(topic = MQConstants.TOPIC_MESSAGE, consumerGroup = MQConstants.CONSUMER_GROUP
        + "-message", selectorExpression = MQConstants.TAG_SAVE_MESSAGE)
public class MessageConsumer implements RocketMQListener<Message> {

    private final MessageMapper messageMapper;

    @Override
    public void onMessage(Message message) {
        try {
            log.info("消费保存消息: messageId={}, conversationId={}",
                    message.getId(), message.getConversationId());

            // 保存消息到数据库
            messageMapper.insert(message);

            log.info("保存消息成功: messageId={}", message.getId());
        } catch (Exception e) {
            log.error("保存消息失败: messageId={}", message.getId(), e);
            // 这里可以实现重试逻辑或者记录到死信队列
        }
    }
}
