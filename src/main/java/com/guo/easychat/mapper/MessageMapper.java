package com.guo.easychat.mapper;

import com.guo.easychat.dto.MessageDTO;
import com.guo.easychat.entity.Message;
import com.guo.easychat.entity.MessageStatus;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 消息 Mapper
 */
@Mapper
public interface MessageMapper {

    /**
     * 插入消息
     * 
     * @param message 消息实体
     */
    @Insert("INSERT INTO t_message (conversation_id, sender_id, receiver_id, content, message_type, status) " +
            "VALUES (#{conversationId}, #{senderId}, #{receiverId}, #{content}, #{messageType}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Message message);

    /**
     * 根据ID查询消息
     * 
     * @param id 消息ID
     * @return 消息实体
     */
    @Select("SELECT * FROM t_message WHERE id = #{id}")
    Message findById(@Param("id") Long id);

    /**
     * 更新消息状态
     * 
     * @param id     消息ID
     * @param status 新状态
     */
    @Update("UPDATE t_message SET status = #{status} WHERE id = #{id}")
    void updateStatus(@Param("id") Long id, @Param("status") MessageStatus status);

    /**
     * 删除消息（撤回）
     * 
     * @param id 消息ID
     */
    @Delete("DELETE FROM t_message WHERE id = #{id}")
    void deleteById(@Param("id") Long id);

    /**
     * 查询会话的消息列表（分页，带用户信息）
     * 复杂查询，使用 XML 实现
     * 
     * @param conversationId 会话ID
     * @param offset         偏移量
     * @param limit          限制数量
     * @return 消息DTO列表
     */
    List<MessageDTO> findMessagesByConversationId(@Param("conversationId") Long conversationId,
            @Param("offset") int offset,
            @Param("limit") int limit);

    /**
     * 统计会话的消息数量
     * 
     * @param conversationId 会话ID
     * @return 消息数量
     */
    @Select("SELECT COUNT(*) FROM t_message WHERE conversation_id = #{conversationId}")
    int countByConversationId(@Param("conversationId") Long conversationId);

    /**
     * 查询用户在会话中的未读消息数
     * 
     * @param conversationId 会话ID
     * @param userId         用户ID（接收者）
     * @return 未读消息数
     */
    @Select("SELECT COUNT(*) FROM t_message " +
            "WHERE conversation_id = #{conversationId} " +
            "AND receiver_id = #{userId} " +
            "AND status != 'READ'")
    int countUnreadMessages(@Param("conversationId") Long conversationId,
            @Param("userId") Long userId);

    /**
     * 批量更新消息状态为已读
     * 
     * @param conversationId 会话ID
     * @param userId         用户ID（接收者）
     */
    @Update("UPDATE t_message SET status = 'READ' " +
            "WHERE conversation_id = #{conversationId} " +
            "AND receiver_id = #{userId} " +
            "AND status != 'READ'")
    void markMessagesAsRead(@Param("conversationId") Long conversationId,
            @Param("userId") Long userId);

    /**
     * 查询用户的所有未读消息数
     * 
     * @param userId 用户ID（接收者）
     * @return 总未读消息数
     */
    @Select("SELECT COUNT(*) FROM t_message " +
            "WHERE receiver_id = #{userId} AND status != 'READ'")
    int countAllUnreadMessages(@Param("userId") Long userId);

    /**
     * 查询用户的离线消息
     * 复杂查询，使用 XML 实现
     * 
     * @param userId 用户ID
     * @param limit  限制数量
     * @return 消息DTO列表
     */
    List<MessageDTO> findOfflineMessages(@Param("userId") Long userId,
            @Param("limit") int limit);
}
