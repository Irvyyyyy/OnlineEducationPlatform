package com.example.onlineeducationplatform.mapper;

import com.example.onlineeducationplatform.model.User;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface UserMapper {

    @Select("SELECT * FROM users WHERE id = #{id} AND status = 1")
    User selectById(@Param("id") Integer id);

    @Select("SELECT * FROM users WHERE username = #{username} AND status = 1")
    User selectByUsername(@Param("username") String username);

    @Select("SELECT * FROM users WHERE email = #{email} AND status = 1")
    User selectByEmail(@Param("email") String email);

    @Select("SELECT * FROM users WHERE status = 1 ORDER BY id DESC")
    List<User> selectAll();

    @Select("SELECT COUNT(*) FROM users WHERE status = 1")
    int count();

    @Insert("INSERT INTO users(username, password, email, phone, avatar, status, create_time) " +
            "VALUES(#{username}, #{password}, #{email}, #{phone}, #{avatar}, #{status}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);

    @Update("UPDATE users SET username=#{username}, email=#{email}, phone=#{phone}, " +
            "avatar=#{avatar}, update_time=NOW() WHERE id=#{id}")
    int update(User user);

    @Update("UPDATE users SET password=#{password}, update_time=NOW() WHERE id=#{id}")
    int updatePassword(@Param("id") Integer id, @Param("password") String password);

    @Update("UPDATE users SET status=#{status}, update_time=NOW() WHERE id=#{id}")
    int updateStatus(@Param("id") Integer id, @Param("status") Integer status);

    @Delete("DELETE FROM users WHERE id = #{id}")
    int delete(@Param("id") Integer id);
}