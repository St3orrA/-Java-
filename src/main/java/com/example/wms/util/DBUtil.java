package com.example.wms.util;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * JDBC 连接工具类。
 * 连接信息从 classpath 下的 db.properties 读取，不写死在代码里。
 */
public final class DBUtil {

    private static final String CONFIG_RESOURCE = "/db.properties";
    private static Properties config;

    static {
        try {
            // 显式加载驱动，保证打包后也能正确注册
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("未找到 MySQL JDBC 驱动，请检查 Maven 依赖。", e);
        }
    }

    private DBUtil() {
    }

    private static synchronized Properties loadConfig() {
        if (config != null) {
            return config;
        }

        Properties properties = new Properties();
        try (InputStream input = DBUtil.class.getResourceAsStream(CONFIG_RESOURCE)) {
            if (input == null) {
                throw new IllegalStateException(
                        "未找到数据库配置文件 db.properties，请参考 src/main/resources/db.properties.example 创建。");
            }
            try (Reader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
                properties.load(reader);
            }
        } catch (IOException e) {
            throw new IllegalStateException("读取数据库配置文件失败：" + e.getMessage(), e);
        }

        String url = properties.getProperty("db.url");
        String user = properties.getProperty("db.user");
        String password = properties.getProperty("db.password");
        if (url == null || url.isBlank() || user == null || user.isBlank() || password == null) {
            throw new IllegalStateException("db.properties 中必须完整配置 db.url、db.user、db.password。");
        }

        config = properties;
        return config;
    }

    public static Connection getConnection() throws SQLException {
        Properties properties = loadConfig();
        return DriverManager.getConnection(
                properties.getProperty("db.url"),
                properties.getProperty("db.user"),
                properties.getProperty("db.password"));
    }

    /**
     * 测试数据库连接是否可用。登录成功后调用，提前暴露数据库未启动或配置错误的问题。
     */
    public static void testConnection() throws SQLException {
        try (Connection ignored = getConnection()) {
            // 能建立连接即可
        }
    }
}
