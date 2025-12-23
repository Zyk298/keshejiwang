package com.guo.easychat.mapper;

import com.guo.easychat.dto.FriendDTO;
import com.guo.easychat.entity.Friend;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 好友关系 Mapper
 */
@Mapper
public interface FriendMapper {

    /**
     * 插入好友关系
     *
     * @param friend 好友关系
     */
    @Insert("INSERT INTO t_friend (user_id, friend_id, remark) " +
            "VALUES (#{userId}, #{friendId}, #{remark})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Friend friend);

    /**
     * 删除好友关系
     *
     * @param userId   用户ID
     * @param friendId 好友ID
     */
    @Delete("DELETE FROM t_friend WHERE user_id = #{userId} AND friend_id = #{friendId}")
    void delete(@Param("userId") Long userId, @Param("friendId") Long friendId);

    /**
     * 更新好友备注
     *
     * @param userId   用户ID
     * @param friendId 好友ID
     * @param remark   备注
     */
    @Update("UPDATE t_friend SET remark = #{remark} WHERE user_id = #{userId} AND friend_id = #{friendId}")
    void updateRemark(@Param("userId") Long userId, @Param("friendId") Long friendId, @Param("remark") String remark);

    /**
     * 检查是否是好友
     *
     * @param userId   用户ID
     * @param friendId 好友ID
     * @return 是否是好友（1=是，0=否）
     */
    @Select("SELECT COUNT(*) FROM t_friend WHERE user_id = #{userId} AND friend_id = #{friendId}")
    int isFriend(@Param("userId") Long userId, @Param("friendId") Long friendId);

    /**
     * 查询好友列表（关联用户资料）
     *
     * @param userId 用户ID
     * @return 好友列表
     */
    List<FriendDTO> findFriendsByUserId(@Param("userId") Long userId);

    /**
     * 统计好友数量
     *
     * @param userId 用户ID
     * @return 好友数量
     */
    @Select("SELECT COUNT(*) FROM t_friend WHERE user_id = #{userId}")
    int countFriends(@Param("userId") Long userId);
}
