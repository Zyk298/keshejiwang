package com.guo.easychat.mapper;

import com.guo.easychat.dto.FriendRequestDTO;
import com.guo.easychat.entity.FriendRequest;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 好友请求 Mapper
 */
@Mapper
public interface FriendRequestMapper {

    /**
     * 插入好友请求
     *
     * @param request 好友请求
     */
    @Insert("INSERT INTO t_friend_request (from_user_id, to_user_id, message, status) " +
            "VALUES (#{fromUserId}, #{toUserId}, #{message}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(FriendRequest request);

    /**
     * 更新请求状态
     *
     * @param id     请求ID
     * @param status 新状态
     */
    @Update("UPDATE t_friend_request SET status = #{status}, updated_at = NOW() WHERE id = #{id}")
    void updateStatus(@Param("id") Long id, @Param("status") String status);

    /**
     * 根据ID查询请求
     *
     * @param id 请求ID
     * @return 好友请求
     */
    @Select("SELECT * FROM t_friend_request WHERE id = #{id}")
    @Results(id = "friendRequestMap", value = {
            @Result(property = "id", column = "id"),
            @Result(property = "fromUserId", column = "from_user_id"),
            @Result(property = "toUserId", column = "to_user_id"),
            @Result(property = "message", column = "message"),
            @Result(property = "status", column = "status"),
            @Result(property = "createdAt", column = "created_at"),
            @Result(property = "updatedAt", column = "updated_at")
    })
    FriendRequest findById(@Param("id") Long id);

    /**
     * 检查是否存在待处理的请求
     *
     * @param fromUserId 发起者ID
     * @param toUserId   接收者ID
     * @return 是否存在（1=存在，0=不存在）
     */
    @Select("SELECT COUNT(*) FROM t_friend_request " +
            "WHERE from_user_id = #{fromUserId} AND to_user_id = #{toUserId} AND status = 'PENDING'")
    int hasPendingRequest(@Param("fromUserId") Long fromUserId, @Param("toUserId") Long toUserId);

    /**
     * 查询收到的好友请求（关联用户资料）
     *
     * @param userId 用户ID
     * @param status 状态（可选）
     * @return 好友请求列表
     */
    List<FriendRequestDTO> findReceivedRequests(@Param("userId") Long userId, @Param("status") String status);

    /**
     * 查询发送的好友请求（关联用户资料）
     *
     * @param userId 用户ID
     * @param status 状态（可选）
     * @return 好友请求列表
     */
    List<FriendRequestDTO> findSentRequests(@Param("userId") Long userId, @Param("status") String status);
}
