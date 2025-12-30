package com.example.onlineeducationplatform.service;

import com.example.onlineeducationplatform.model.User;
import java.util.List;

public interface UserService {

    // 查询
    User getUserById(Integer id);
    User getUserByUsername(String username);
    List<User> getAllUsers();
    int getUserCount();

    // 增删改
    boolean addUser(User user);
    boolean updateUser(User user);
    boolean deleteUser(Integer id);
    boolean changePassword(Integer id, String oldPassword, String newPassword);
    boolean changeUserStatus(Integer id, Integer status);

    // 业务逻辑
    boolean validateUser(String username, String password);
    boolean checkUsernameExists(String username);
    boolean checkEmailExists(String email);

    // 登录注册
    User login(String username, String password);
    User register(User user);
}