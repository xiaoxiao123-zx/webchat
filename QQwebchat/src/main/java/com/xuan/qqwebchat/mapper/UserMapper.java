package com.xuan.qqwebchat.mapper;

import com.xuan.qqwebchat.pojo.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface UserMapper {

    @Insert("INSERT INTO users(id, username, password, create_time) VALUES(#{id}, #{username}, #{password}, #{createTime})")
    int insert(User user);

    @Select("SELECT id, username, password, security_question, security_answer, create_time FROM users WHERE id = #{id}")
    User findById(String id);

    @Select("SELECT id, username, password, security_question, security_answer, create_time FROM users WHERE username = #{username}")
    User findByUsername(String username);

    @Select("SELECT COUNT(*) FROM users WHERE username = #{username}")
    int countByUsername(String username);

    @Update("UPDATE users SET password = #{password} WHERE id = #{id}")
    int updatePassword(String id, String password);

    @Update("UPDATE users SET security_question = #{question}, security_answer = #{answer} WHERE id = #{id}")
    int updateSecurityQA(String id, String question, String answer);
}
