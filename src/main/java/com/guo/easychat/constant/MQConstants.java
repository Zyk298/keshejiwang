package com.guo.easychat.constant;

/**
 * RocketMQ 主题和标签常量
 */
public class MQConstants {

    /**
     * 消息主题
     */
    public static final String TOPIC_MESSAGE = "easychat-message";

    /**
     * 会话主题
     */
    public static final String TOPIC_CONVERSATION = "easychat-conversation";

    /**
     * 标签：保存消息
     */
    public static final String TAG_SAVE_MESSAGE = "save-message";

    /**
     * 标签：更新会话
     */
    public static final String TAG_UPDATE_CONVERSATION = "update-conversation";

    /**
     * 标签：更新未读数
     */
    public static final String TAG_UPDATE_UNREAD = "update-unread";

    /**
     * 消费者组
     */
    public static final String CONSUMER_GROUP = "easychat-consumer-group";
}
