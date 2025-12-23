package com.guo.easychat.mapper;

import com.guo.easychat.dto.ConversationDTO;
import com.guo.easychat.entity.Conversation;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 会话 Mapper
 */
@Mapper
public interface ConversationMapper {

    /**
     * 插入会话
     * 
     * @param conversation 会话实体
     */
    @Insert("INSERT INTO t_conversation (user1_id, user2_id, last_message_id, last_message_time) " +
            "VALUES (#{user1Id}, #{user2Id}, #{lastMessageId}, #{lastMessageTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Conversation conversation);

    /**
     * 根据ID查询会话
     * 
     * @param id 会话ID
     * @return 会话实体
     */
    @Select("SELECT * FROM t_conversation WHERE id = #{id}")
    Conversation findById(@Param("id") Long id);

    /**
     * 根据两个用户ID查询会话
     * 
     * @param user1Id 用户1 ID (较小)
     * @param user2Id 用户2 ID (较大)
     * @return 会话实体
     */
    @Select("SELECT * FROM t_conversation WHERE user1_id = #{user1Id} AND user2_id = #{user2Id}")
    Conversation findByUserIds(@Param("user1Id") Long user1Id, @Param("user2Id") Long user2Id);

    /**
     * 更新会话最后消息信息
     * 
     * @param id              会话ID
     * @param lastMessageId   最后消息ID
     * @param lastMessageTime 最后消息时间
     */
    @Update("UPDATE t_conversation SET last_message_id = #{lastMessageId}, " +
            "last_message_time = #{lastMessageTime} WHERE id = #{id}")
    void updateLastMessage(@Param("id") Long id,
            @Param("lastMessageId") Long lastMessageId,
            @Param("lastMessageTime") LocalDateTime lastMessageTime);

    /**
     * 删除会话
     * 
     * @param id 会话ID
     */
    @Delete("DELETE FROM t_conversation WHERE id = #{id}")
    void deleteById(@Param("id") Long id);

    /**
     * 查询用户的会话列表（带分页）
     * 复杂查询，使用 XML 实现
     * 
     * @param userId 用户ID
     * @param offset 偏移量
     * @param limit  限制数量
     * @return 会话DTO列表
     */
    List<ConversationDTO> findConversationsByUserId(@Param("userId") Long userId,
            @Param("offset") int offset,
            @Param("limit") int limit);

    /**
     * 统计用户的会话数量
     * 
     * @param userId 用户ID
     * @return 会话数量
     */
    @Select("SELECT COUNT(*) FROM t_conversation " +
            "WHERE user1_id = #{userId} OR user2_id = #{userId}")
    int countByUserId(@Param("userId") Long userId);

    /**
     * 检查会话是否存在
     * 
     * @param user1Id 用户1 ID
     * @param user2Id 用户2 ID
     * @return 是否存在
     */
    @Select("SELECT COUNT(*) > 0 FROM t_conversation " +
            "WHERE user1_id = #{user1Id} AND user2_id = #{user2Id}")
    boolean exists(@Param("user1Id") Long user1Id, @Param("user2Id") Long user2Id);
}
