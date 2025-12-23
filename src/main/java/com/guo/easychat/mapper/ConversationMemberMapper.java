package com.guo.easychat.mapper;

import com.guo.easychat.entity.ConversationMember;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;

/**
 * 会话成员 Mapper
 */
@Mapper
public interface ConversationMemberMapper {

    /**
     * 插入会话成员
     * 
     * @param member 会话成员实体
     */
    @Insert("INSERT INTO t_conversation_member (conversation_id, user_id, unread_count, last_read_message_id, last_read_at) "
            +
            "VALUES (#{conversationId}, #{userId}, #{unreadCount}, #{lastReadMessageId}, #{lastReadAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(ConversationMember member);

    /**
     * 根据会话ID和用户ID查询会话成员
     * 
     * @param conversationId 会话ID
     * @param userId         用户ID
     * @return 会话成员实体
     */
    @Select("SELECT * FROM t_conversation_member " +
            "WHERE conversation_id = #{conversationId} AND user_id = #{userId}")
    ConversationMember findByConversationIdAndUserId(@Param("conversationId") Long conversationId,
            @Param("userId") Long userId);

    /**
     * 增加未读消息数
     * 
     * @param conversationId 会话ID
     * @param userId         用户ID
     * @param increment      增量（默认为1）
     */
    @Update("UPDATE t_conversation_member " +
            "SET unread_count = unread_count + #{increment} " +
            "WHERE conversation_id = #{conversationId} AND user_id = #{userId}")
    void incrementUnreadCount(@Param("conversationId") Long conversationId,
            @Param("userId") Long userId,
            @Param("increment") int increment);

    /**
     * 重置未读消息数为0
     * 
     * @param conversationId 会话ID
     * @param userId         用户ID
     */
    @Update("UPDATE t_conversation_member " +
            "SET unread_count = 0, last_read_at = #{lastReadAt} " +
            "WHERE conversation_id = #{conversationId} AND user_id = #{userId}")
    void resetUnreadCount(@Param("conversationId") Long conversationId,
            @Param("userId") Long userId,
            @Param("lastReadAt") LocalDateTime lastReadAt);

    /**
     * 更新最后已读消息
     * 
     * @param conversationId    会话ID
     * @param userId            用户ID
     * @param lastReadMessageId 最后已读消息ID
     * @param lastReadAt        最后阅读时间
     */
    @Update("UPDATE t_conversation_member " +
            "SET last_read_message_id = #{lastReadMessageId}, last_read_at = #{lastReadAt} " +
            "WHERE conversation_id = #{conversationId} AND user_id = #{userId}")
    void updateLastReadMessage(@Param("conversationId") Long conversationId,
            @Param("userId") Long userId,
            @Param("lastReadMessageId") Long lastReadMessageId,
            @Param("lastReadAt") LocalDateTime lastReadAt);

    /**
     * 获取用户的未读消息数
     * 
     * @param conversationId 会话ID
     * @param userId         用户ID
     * @return 未读消息数
     */
    @Select("SELECT COALESCE(unread_count, 0) FROM t_conversation_member " +
            "WHERE conversation_id = #{conversationId} AND user_id = #{userId}")
    int getUnreadCount(@Param("conversationId") Long conversationId,
            @Param("userId") Long userId);

    /**
     * 获取用户的总未读消息数
     * 
     * @param userId 用户ID
     * @return 总未读消息数
     */
    @Select("SELECT COALESCE(SUM(unread_count), 0) FROM t_conversation_member " +
            "WHERE user_id = #{userId}")
    int getTotalUnreadCount(@Param("userId") Long userId);

    /**
     * 删除会话成员
     * 
     * @param conversationId 会话ID
     * @param userId         用户ID
     */
    @Delete("DELETE FROM t_conversation_member " +
            "WHERE conversation_id = #{conversationId} AND user_id = #{userId}")
    void delete(@Param("conversationId") Long conversationId, @Param("userId") Long userId);

    /**
     * 检查会话成员是否存在
     * 
     * @param conversationId 会话ID
     * @param userId         用户ID
     * @return 是否存在
     */
    @Select("SELECT COUNT(*) > 0 FROM t_conversation_member " +
            "WHERE conversation_id = #{conversationId} AND user_id = #{userId}")
    boolean exists(@Param("conversationId") Long conversationId, @Param("userId") Long userId);
}
