package com.example.aichat.mapper;

import com.example.aichat.domain.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserMapper {

    List<User> findAll();

    User findById(@Param("id") Long id);

    User findByPhone(@Param("phone") String phone);

    int insert(User user);

    int updateLoginCode(@Param("id") Long id, @Param("loginCode") String loginCode);

    User findByPhoneAndPassword(@Param("phone") String phone, @Param("passwordHash") String passwordHash);
}
