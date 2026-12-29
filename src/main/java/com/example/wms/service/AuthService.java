package com.example.wms.service;

/**
 * 极简管理员登录。
 * 第一版不建立用户表，账号密码固定在代码中。
 */
public class AuthService {

    public static final String ADMIN_USERNAME = "admin";
    public static final String ADMIN_PASSWORD = "123456";

    public boolean login(String username, String password) {
        return ADMIN_USERNAME.equals(username) && ADMIN_PASSWORD.equals(password);
    }
}
