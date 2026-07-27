package com.example.mybatisexample.factory;

import com.example.mybatisexample.config.DatabaseConfig;
import com.example.mybatisexample.mapper.BookTagMapper;
import com.example.mybatisexample.mapper.BookXmlMapper;
import com.example.mybatisexample.mapper.ReaderAnnotationMapper;
import com.example.mybatisexample.model.Book;
import com.example.mybatisexample.model.BookDetail;
import com.example.mybatisexample.model.BookSearchCondition;
import com.example.mybatisexample.model.BookTag;
import com.example.mybatisexample.model.CategoryBookCount;
import com.example.mybatisexample.model.Reader;
import org.apache.ibatis.datasource.pooled.PooledDataSource;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;
import org.apache.ibatis.transaction.TransactionFactory;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;
import java.util.Properties;

/**
 * SqlSessionFactory 工厂。
 *
 * <p>MyBatis 的核心入口是 SqlSessionFactory。它通常在应用启动时创建一次，
 * 后续每次数据库操作再通过它打开 SqlSession。</p>
 */
public final class MyBatisSqlSessionFactory {
    /**
     * MyBatis XML 配置文件路径。
     */
    private static final String MYBATIS_CONFIG = "mybatis-config.xml";

    /**
     * 基于 XML 配置创建的 SqlSessionFactory。
     */
    private static final SqlSessionFactory XML_SQL_SESSION_FACTORY = buildFromXml();

    /**
     * 工具类不需要创建实例。
     */
    private MyBatisSqlSessionFactory() {
    }

    /**
     * 获取基于 XML 配置的 SqlSessionFactory。
     *
     * @return SqlSessionFactory
     */
    public static SqlSessionFactory getSqlSessionFactory() {
        return XML_SQL_SESSION_FACTORY;
    }

    /**
     * 打开一个默认 SqlSession。
     *
     * <p>默认 SqlSession 的 autoCommit=false，需要调用 commit 才会提交写操作。</p>
     *
     * @return SqlSession
     */
    public static SqlSession openSession() {
        return XML_SQL_SESSION_FACTORY.openSession();
    }

    /**
     * 打开一个指定自动提交行为的 SqlSession。
     *
     * @param autoCommit 是否自动提交
     * @return SqlSession
     */
    public static SqlSession openSession(boolean autoCommit) {
        return XML_SQL_SESSION_FACTORY.openSession(autoCommit);
    }

    /**
     * 使用 SqlSession 执行一段代码，并自动关闭 SqlSession。
     *
     * @param callback SqlSession 回调
     * @param <T> 返回值类型
     * @return 回调返回值
     */
    public static <T> T execute(SqlSessionCallback<T> callback) {
        try (SqlSession sqlSession = openSession()) {
            return callback.doWithSqlSession(sqlSession);
        }
    }

    /**
     * 在 MyBatis 事务中执行一段代码。
     *
     * <p>执行成功时提交，出现 RuntimeException 时回滚。
     * MyBatis 的许多数据库异常会包装成 RuntimeException。</p>
     *
     * @param callback SqlSession 回调
     * @param <T> 返回值类型
     * @return 回调返回值
     */
    public static <T> T executeInTransaction(SqlSessionCallback<T> callback) {
        try (SqlSession sqlSession = openSession(false)) {
            try {
                T result = callback.doWithSqlSession(sqlSession);
                sqlSession.commit();
                return result;
            } catch (RuntimeException ex) {
                sqlSession.rollback();
                throw ex;
            }
        }
    }

    /**
     * 测试数据库是否可以连接。
     *
     * @return 可以连接返回 true，否则返回 false
     */
    public static boolean canConnect() {
        try (SqlSession sqlSession = openSession()) {
            return sqlSession.getConnection().isValid(2);
        } catch (RuntimeException | SQLException ex) {
            return false;
        }
    }

    /**
     * 使用 Java 代码配置创建 SqlSessionFactory。
     *
     * <p>官方文档除了 XML 配置，也支持纯 Java 配置。
     * 这个方法用于演示配置对象如何一步步组装。</p>
     *
     * @return SqlSessionFactory
     */
    public static SqlSessionFactory buildFromJavaConfig() {
        DataSource dataSource = new PooledDataSource(
                "com.mysql.jdbc.Driver",
                DatabaseConfig.getUrl(),
                DatabaseConfig.getUser(),
                DatabaseConfig.getPassword()
        );
        TransactionFactory transactionFactory = new JdbcTransactionFactory();
        Environment environment = new Environment("java-config", transactionFactory, dataSource);
        Configuration configuration = new Configuration(environment);
        configuration.setMapUnderscoreToCamelCase(true);
        configuration.getTypeAliasRegistry().registerAlias("Book", Book.class);
        configuration.getTypeAliasRegistry().registerAlias("BookDetail", BookDetail.class);
        configuration.getTypeAliasRegistry().registerAlias("BookSearchCondition", BookSearchCondition.class);
        configuration.getTypeAliasRegistry().registerAlias("BookTag", BookTag.class);
        configuration.getTypeAliasRegistry().registerAlias("CategoryBookCount", CategoryBookCount.class);
        configuration.getTypeAliasRegistry().registerAlias("Reader", Reader.class);
        configuration.addMapper(BookXmlMapper.class);
        configuration.addMapper(BookTagMapper.class);
        configuration.addMapper(ReaderAnnotationMapper.class);
        return new SqlSessionFactoryBuilder().build(configuration);
    }

    /**
     * 读取 XML 配置并创建 SqlSessionFactory。
     *
     * @return SqlSessionFactory
     */
    private static SqlSessionFactory buildFromXml() {
        try (InputStream inputStream = Resources.getResourceAsStream(MYBATIS_CONFIG)) {
            Properties properties = new Properties();
            properties.setProperty("jdbc.url", DatabaseConfig.getUrl());
            properties.setProperty("jdbc.username", DatabaseConfig.getUser());
            properties.setProperty("jdbc.password", DatabaseConfig.getPassword());
            return new SqlSessionFactoryBuilder().build(inputStream, "development", properties);
        } catch (IOException ex) {
            throw new IllegalStateException("Cannot load MyBatis config: " + MYBATIS_CONFIG, ex);
        }
    }

    /**
     * SqlSession 回调。
     *
     * @param <T> 返回值类型
     */
    @FunctionalInterface
    public interface SqlSessionCallback<T> {
        /**
         * 使用 SqlSession 执行 MyBatis 操作。
         *
         * @param sqlSession MyBatis 会话
         * @return 执行结果
         */
        T doWithSqlSession(SqlSession sqlSession);
    }
}
