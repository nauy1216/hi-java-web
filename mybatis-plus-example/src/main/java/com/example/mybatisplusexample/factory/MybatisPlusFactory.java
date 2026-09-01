package com.example.mybatisplusexample.factory;

import com.alibaba.druid.pool.DruidDataSource;
import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.MybatisSqlSessionFactoryBuilder;
import com.baomidou.mybatisplus.core.config.GlobalConfig;
import com.baomidou.mybatisplus.core.toolkit.GlobalConfigUtils;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.BlockAttackInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.OptimisticLockerInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.example.mybatisplusexample.config.AuditMetaObjectHandler;
import com.example.mybatisplusexample.config.DatabaseConfig;
import com.example.mybatisplusexample.mapper.BookMapper;
import com.example.mybatisplusexample.mapper.LearningUserMapper;
import org.apache.ibatis.logging.slf4j.Slf4jImpl;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;

import java.sql.SQLException;

/**
 * 纯 Java 配置的 Druid 和 MyBatis-Plus 工厂。
 *
 * <p>项目刻意不接入 Spring，便于直接观察 MyBatis-Plus 的必要组件。</p>
 */
public final class MybatisPlusFactory {
    private static final DruidDataSource DATA_SOURCE = createDataSource();
    private static final SqlSessionFactory SQL_SESSION_FACTORY = createSqlSessionFactory();

    private MybatisPlusFactory() {
    }

    public static DruidDataSource getDataSource() {
        return DATA_SOURCE;
    }

    public static SqlSessionFactory getSqlSessionFactory() {
        return SQL_SESSION_FACTORY;
    }

    public static SqlSession openSession() {
        return SQL_SESSION_FACTORY.openSession();
    }

    public static SqlSession openSession(boolean autoCommit) {
        return SQL_SESSION_FACTORY.openSession(autoCommit);
    }

    /**
     * 在一个事务中执行操作，成功提交，运行时异常则回滚。
     */
    public static <T> T executeInTransaction(SqlSessionCallback<T> callback) {
        try (SqlSession sqlSession = openSession(false)) {
            try {
                T result = callback.execute(sqlSession);
                sqlSession.commit();
                return result;
            } catch (RuntimeException ex) {
                sqlSession.rollback();
                throw ex;
            }
        }
    }

    public static boolean canConnect() {
        try (SqlSession sqlSession = openSession()) {
            return sqlSession.getConnection().isValid(2);
        } catch (RuntimeException | SQLException ex) {
            return false;
        }
    }

    private static DruidDataSource createDataSource() {
        DruidDataSource dataSource = new DruidDataSource();
        dataSource.setName("mybatis-plus-example-druid");
        dataSource.setDriverClassName("com.mysql.jdbc.Driver");
        dataSource.setUrl(DatabaseConfig.getUrl());
        dataSource.setUsername(DatabaseConfig.getUser());
        dataSource.setPassword(DatabaseConfig.getPassword());
        dataSource.setInitialSize(1);
        dataSource.setMinIdle(1);
        dataSource.setMaxActive(8);
        dataSource.setMaxWait(3_000L);
        dataSource.setValidationQuery("SELECT 1");
        dataSource.setTestWhileIdle(true);
        dataSource.setTimeBetweenEvictionRunsMillis(60_000L);
        return dataSource;
    }

    private static SqlSessionFactory createSqlSessionFactory() {
        MybatisConfiguration configuration = new MybatisConfiguration();
        configuration.setMapUnderscoreToCamelCase(true);
        configuration.setLogImpl(Slf4jImpl.class);
        configuration.addMapper(BookMapper.class);
        configuration.addMapper(LearningUserMapper.class);

        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        interceptor.addInnerInterceptor(new BlockAttackInnerInterceptor());
        interceptor.addInnerInterceptor(new OptimisticLockerInnerInterceptor());
        PaginationInnerInterceptor pagination = new PaginationInnerInterceptor(DbType.MYSQL);
        pagination.setMaxLimit(100L);
        interceptor.addInnerInterceptor(pagination);
        configuration.addInterceptor(interceptor);

        GlobalConfig.DbConfig dbConfig = new GlobalConfig.DbConfig();
        dbConfig.setIdType(IdType.AUTO);
        dbConfig.setLogicDeleteField("deleted");
        dbConfig.setLogicNotDeleteValue("0");
        dbConfig.setLogicDeleteValue("1");
        GlobalConfig globalConfig = new GlobalConfig();
        globalConfig.setDbConfig(dbConfig);
        globalConfig.setMetaObjectHandler(new AuditMetaObjectHandler());
        GlobalConfigUtils.setGlobalConfig(configuration, globalConfig);

        Environment environment = new Environment(
                "development",
                new JdbcTransactionFactory(),
                DATA_SOURCE
        );
        configuration.setEnvironment(environment);
        return new MybatisSqlSessionFactoryBuilder().build(configuration);
    }

    @FunctionalInterface
    public interface SqlSessionCallback<T> {
        T execute(SqlSession sqlSession);
    }
}
