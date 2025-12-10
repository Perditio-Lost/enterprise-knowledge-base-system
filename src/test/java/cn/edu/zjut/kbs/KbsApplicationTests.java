package cn.edu.zjut.kbs;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Autowired;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class KbsApplicationTests {

    @Autowired
    private DataSource dataSource;

    @Test
    void contextLoads() {
    }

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