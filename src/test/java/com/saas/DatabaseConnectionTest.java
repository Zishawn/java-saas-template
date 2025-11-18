package com.saas;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 数据库连接测试类
 * 用于验证 PostgreSQL 数据库连接和表结构
 */
@SpringBootTest
class DatabaseConnectionTest {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * 测试数据库连接
     */
    @Test
    void testDatabaseConnection() throws Exception {
        assertNotNull(dataSource, "数据源不能为空");
        
        try (Connection connection = dataSource.getConnection()) {
            assertNotNull(connection, "数据库连接不能为空");
            assertFalse(connection.isClosed(), "数据库连接应该是打开的");
            
            DatabaseMetaData metaData = connection.getMetaData();
            System.out.println("数据库产品名称: " + metaData.getDatabaseProductName());
            System.out.println("数据库产品版本: " + metaData.getDatabaseProductVersion());
            System.out.println("驱动名称: " + metaData.getDriverName());
            System.out.println("驱动版本: " + metaData.getDriverVersion());
            System.out.println("URL: " + metaData.getURL());
            System.out.println("用户名: " + metaData.getUserName());
        }
    }

    /**
     * 测试表是否存在
     */
    @Test
    void testTablesExist() {
        List<String> expectedTables = List.of(
            "user",
            "session",
            "account",
            "verification",
            "payment",
            "user_credit",
            "credit_transaction"
        );

        List<String> existingTables = new ArrayList<>();
        
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            ResultSet tables = metaData.getTables(null, null, "%", new String[]{"TABLE"});
            
            while (tables.next()) {
                String tableName = tables.getString("TABLE_NAME");
                existingTables.add(tableName);
            }
        } catch (Exception e) {
            fail("获取表列表失败: " + e.getMessage());
        }

        System.out.println("数据库中的表:");
        existingTables.forEach(System.out::println);

        for (String expectedTable : expectedTables) {
            assertTrue(
                existingTables.contains(expectedTable),
                "表 '" + expectedTable + "' 不存在"
            );
            System.out.println("✓ 表 '" + expectedTable + "' 存在");
        }
    }

    /**
     * 测试 user 表结构
     */
    @Test
    void testUserTableStructure() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            ResultSet columns = metaData.getColumns(null, null, "user", null);
            
            System.out.println("\nuser 表结构:");
            while (columns.next()) {
                String columnName = columns.getString("COLUMN_NAME");
                String dataType = columns.getString("TYPE_NAME");
                int nullable = columns.getInt("NULLABLE");
                String isNullable = nullable == DatabaseMetaData.columnNullable ? "YES" : "NO";
                
                System.out.printf("  %-20s %-15s NULLABLE: %s%n", 
                    columnName, dataType, isNullable);
            }
        }
    }

    /**
     * 测试查询功能
     */
    @Test
    void testQuery() {
        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM \"user\"", 
            Integer.class
        );
        assertNotNull(count, "用户数量查询结果不能为空");
        System.out.println("当前用户数量: " + count);
    }

    /**
     * 测试插入功能（可选，需要时取消注释）
     */
    // @Test
    // void testInsert() {
    //     String id = UUID.randomUUID().toString();
    //     String name = "Test User";
    //     String email = "test@example.com";
    //     
    //     int rows = jdbcTemplate.update(
    //         "INSERT INTO \"user\" (id, name, email, email_verified, created_at, updated_at) " +
    //         "VALUES (?, ?, ?, ?, ?, ?)",
    //         id, name, email, false, LocalDateTime.now(), LocalDateTime.now()
    //     );
    //     
    //     assertEquals(1, rows, "应该插入1条记录");
    //     
    //     // 清理测试数据
    //     jdbcTemplate.update("DELETE FROM \"user\" WHERE id = ?", id);
    // }
}

