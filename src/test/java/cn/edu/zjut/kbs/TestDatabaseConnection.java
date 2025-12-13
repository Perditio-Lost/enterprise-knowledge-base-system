package cn.edu.zjut.kbs;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class TestDatabaseConnection {
    public static void main(String[] args) {
        String url = "jdbc:postgresql://localhost:5432/knowledge_base";
        String user = "postgres";
        String password = "123456"; // 更新为正确的密码

        try {
            // 加载PostgreSQL JDBC驱动
            Class.forName("org.postgresql.Driver");
            
            // 建立数据库连接
            Connection connection = DriverManager.getConnection(url, user, password);
            
            // 测试查询
            PreparedStatement statement = connection.prepareStatement("SELECT version()");
            ResultSet resultSet = statement.executeQuery();
            
            if (resultSet.next()) {
                System.out.println("数据库连接成功!");
                System.out.println("数据库版本: " + resultSet.getString(1));
            }
            
            // 关闭资源
            resultSet.close();
            statement.close();
            connection.close();
            
        } catch (Exception e) {
            System.err.println("数据库连接失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}