package cn.edu.zjut.kbs;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class DatabaseConnectionTest {

    @Autowired
    private DataSource dataSource;

    @Test
    public void testDatabaseConnection() throws SQLException {
        assertThat(dataSource).isNotNull();
        Connection connection = dataSource.getConnection();
        assertThat(connection).isNotNull();
        assertThat(connection.isValid(1)).isTrue();
        connection.close();
        System.out.println("数据库连接测试成功！");
    }
}