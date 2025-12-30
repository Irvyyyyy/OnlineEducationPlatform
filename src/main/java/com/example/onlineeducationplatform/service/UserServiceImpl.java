package com.example.onlineeducationplatform.service;

import com.example.onlineeducationplatform.mapper.UserMapper;
import com.example.onlineeducationplatform.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    // 密码加密方法
    private String encryptPassword(String password) {
        return DigestUtils.md5DigestAsHex(password.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public User getUserById(Integer id) {
        return userMapper.selectById(id);
    }

    @Override
    public User getUserByUsername(String username) {
        return userMapper.selectByUsername(username);
    }

    @Override
    public List<User> getAllUsers() {
        return userMapper.selectAll();
    }

    @Override
    public int getUserCount() {
        return userMapper.count();
    }

    @Override
    public boolean addUser(User user) {
        try {
            // 加密密码
            user.setPassword(encryptPassword(user.getPassword()));
            user.setStatus(1); // 默认启用
            return userMapper.insert(user) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean updateUser(User user) {
        try {
            return userMapper.update(user) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean deleteUser(Integer id) {
        try {
            return userMapper.delete(id) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean changePassword(Integer id, String oldPassword, String newPassword) {
        User user = getUserById(id);
        if (user != null && user.getPassword().equals(encryptPassword(oldPassword))) {
            return userMapper.updatePassword(id, encryptPassword(newPassword)) > 0;
        }
        return false;
    }

    @Override
    public boolean changeUserStatus(Integer id, Integer status) {
        try {
            return userMapper.updateStatus(id, status) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean validateUser(String username, String password) {
        User user = userMapper.selectByUsername(username);
        return user != null && user.getPassword().equals(encryptPassword(password));
    }

    @Override
    public boolean checkUsernameExists(String username) {
        return userMapper.selectByUsername(username) != null;
    }

    @Override
    public boolean checkEmailExists(String email) {
        return userMapper.selectByEmail(email) != null;
    }

    @Override
    public User login(String username, String password) {
        User user = userMapper.selectByUsername(username);
        if (user != null && user.getPassword().equals(encryptPassword(password))) {
            // 模拟生成token（实际应该用JWT）
            user.setToken("Bearer " + System.currentTimeMillis() + "-" + user.getId());
            // 清除密码
            user.setPassword(null);
            return user;
        }
        return null;
    }

    @Override
    public User register(User user) {
        if (checkUsernameExists(user.getUsername())) {
            throw new RuntimeException("用户名已存在");
        }
        if (checkEmailExists(user.getEmail())) {
            throw new RuntimeException("邮箱已被注册");
        }

        user.setPassword(encryptPassword(user.getPassword()));
        user.setStatus(1);

        if (userMapper.insert(user) > 0) {
            user.setPassword(null);
            user.setToken("Bearer " + System.currentTimeMillis() + "-" + user.getId());
            return user;
        }
        return null;
    }
}