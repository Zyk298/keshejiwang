package com.guo.easychat.mq;

import com.guo.easychat.constant.MQConstants;
import com.guo.easychat.entity.ConversationMember;
import com.guo.easychat.mapper.ConversationMemberMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 未读数更新消费者
 */
@Slf4j
@Component
@RequiredArgsConstructor
@RocketMQMessageListener(topic = MQConstants.TOPIC_CONVERSATION, consumerGroup = MQConstants.CONSUMER_GROUP
        + "-unread", selectorExpression = MQConstants.TAG_UPDATE_UNREAD)
public class UnreadCountUpdateConsumer implements RocketMQListener<Map<String, Object>> {

    private final ConversationMemberMapper conversationMemberMapper;

    @Override
    public void onMessage(Map<String, Object> message) {
        try {
            Long conversationId = Long.parseLong(message.get("conversationId").toString());
            Long userId = Long.parseLong(message.get("userId").toString());
            int increment = Integer.parseInt(message.get("increment").toString());

            log.info("消费更新未读数: conversationId={}, userId={}, increment={}",
                    conversationId, userId, increment);

            // 检查会话成员是否存在
            if (!conversationMemberMapper.exists(conversationId, userId)) {
                // 如果不存在，创建会话成员
                ConversationMember member = new ConversationMember();
                member.setConversationId(conversationId);
                member.setUserId(userId);
                member.setUnreadCount(Math.max(0, increment));
                conversationMemberMapper.insert(member);
                log.info("创建会话成员: conversationId={}, userId={}", conversationId, userId);
            } else {
                // 更新未读数
                conversationMemberMapper.incrementUnreadCount(conversationId, userId, increment);
                log.info("更新未读数成功: conversationId={}, userId={}, increment={}",
                        conversationId, userId, increment);
            }
        } catch (Exception e) {
            log.error("更新未读数失败", e);
        }
    }
}
