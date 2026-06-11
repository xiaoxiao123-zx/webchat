package com.xuan.qqwebchat.mapper;

import com.xuan.qqwebchat.pojo.ChatMessage;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface ChatMessageMapper {

    @Insert("INSERT INTO messages(from_user_id, to_user_id, content, msg_type, delivered, create_time) " +
            "VALUES(#{fromUserId}, #{toUserId}, #{content}, #{msgType}, #{delivered}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ChatMessage message);

    /** 查未送达的消息 */
    @Select("SELECT * FROM messages WHERE to_user_id = #{userId} AND delivered = 0 ORDER BY create_time ASC")
    List<ChatMessage> findUndelivered(String userId);

    /** 标记为已送达 */
    @Update("UPDATE messages SET delivered = 1 WHERE id = #{id}")
    int markDelivered(Long id);

    /** 查两人之间的历史消息（分页） */
    @Select("SELECT * FROM messages WHERE " +
            "((from_user_id = #{userId1} AND to_user_id = #{userId2}) " +
            "OR (from_user_id = #{userId2} AND to_user_id = #{userId1})) " +
            "ORDER BY create_time DESC LIMIT #{limit} OFFSET #{offset}")
    List<ChatMessage> findHistory(String userId1, String userId2, int offset, int limit);

    /** 获取当前用户的所有会话对象ID */
    @Select("SELECT DISTINCT CASE WHEN from_user_id = #{userId} THEN to_user_id ELSE from_user_id END " +
            "FROM messages WHERE from_user_id = #{userId} OR to_user_id = #{userId}")
    List<String> findPeerIds(String userId);

    /** 两人之间最后一条消息 */
    @Select("SELECT * FROM messages WHERE " +
            "(from_user_id = #{userId1} AND to_user_id = #{userId2}) " +
            "OR (from_user_id = #{userId2} AND to_user_id = #{userId1}) " +
            "ORDER BY create_time DESC LIMIT 1")
    ChatMessage findLastMessage(String userId1, String userId2);

    /** 来自某人的未读消息数 */
    @Select("SELECT COUNT(*) FROM messages WHERE to_user_id = #{userId} AND from_user_id = #{fromUserId} AND delivered = 0")
    int countUnread(String userId, String fromUserId);
}
