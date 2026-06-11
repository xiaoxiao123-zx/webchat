package com.xuan.qqwebchat.mapper;

import com.xuan.qqwebchat.pojo.Friend;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface FriendMapper {

    @Insert("INSERT INTO friends(user_id, friend_id, status, create_time, update_time) VALUES(#{userId}, #{friendId}, #{status}, #{createTime}, #{updateTime})")
    int insert(Friend friend);

    @Update("UPDATE friends SET status = #{status}, update_time = #{updateTime} WHERE id = #{id}")
    int updateStatus(Friend friend);

    @Select("SELECT * FROM friends WHERE user_id = #{userId} AND friend_id = #{friendId}")
    Friend findByUserAndFriend(String userId, String friendId);

    @Select("SELECT * FROM friends WHERE id = #{id}")
    Friend findById(Long id);

    /** 查我的好友 (双向, ACCEPTED) */
    @Select("SELECT * FROM friends WHERE (user_id = #{userId} OR friend_id = #{userId}) AND status = 'ACCEPTED'")
    List<Friend> findFriendsByUserId(String userId);

    /** 查发给我的待处理申请 */
    @Select("SELECT * FROM friends WHERE friend_id = #{userId} AND status = 'PENDING'")
    List<Friend> findPendingRequests(String userId);

    /** 删除好友关系 (双向删除) */
    @org.apache.ibatis.annotations.Delete("DELETE FROM friends WHERE (user_id = #{userId} AND friend_id = #{friendId}) OR (user_id = #{friendId} AND friend_id = #{userId})")
    int deleteByUsers(String userId, String friendId);
}
