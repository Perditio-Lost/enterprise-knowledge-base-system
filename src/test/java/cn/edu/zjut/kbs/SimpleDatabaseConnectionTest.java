package cn.edu.zjut.kbs;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class SimpleDatabaseConnectionTest {
    
    public static void main(String[] args) {
        String url = "jdbc:postgresql://localhost:5432/knowledge_base";
        String user = "postgres";
        String password = "123456";  // 使用默认密码 postgres
        
        System.out.println("尝试连接到数据库: " + url);
        
        try {
            // 加载 PostgreSQL JDBC 驱动
            Class.forName("org.postgresql.Driver");
            System.out.println("PostgreSQL JDBC 驱动加载成功");
            
            // 建立连接
            Connection connection = DriverManager.getConnection(url, user, password);
            System.out.println("数据库连接成功！");
            
            // 测试简单查询
            Statement statement = connection.createStatement();
            statement.execute("SELECT 1");
            System.out.println("简单查询执行成功！");
            
            // 关闭连接
            statement.close();
            connection.close();
            System.out.println("数据库连接已关闭");
            
        } catch (ClassNotFoundException e) {
            System.err.println("找不到 PostgreSQL JDBC 驱动: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("数据库连接失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}