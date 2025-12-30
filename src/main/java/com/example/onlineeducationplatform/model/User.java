package com.example.onlineeducationplatform.model;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

import java.util.Date;

@Data
public class User {
    private Integer id;
    private String username;

    @JSONField(serialize = false)  // 序列化时忽略密码
    private String password;

    private String email;
    private String phone;
    private String avatar;
    private Integer status;

    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    // 登录相关字段
    @JSONField(serialize = false)
    private String token;

    private String[] roles = {"user"}; // 默认角色

    // 构造方法
    public User() {}

    public User(String username, String password, String email) {
        this.username = username;
        this.password = password;
        this.email = email;
        this.status = 1; // 默认启用
    }
}