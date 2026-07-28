package com.example.minimybatis.binding;

import com.example.minimybatis.session.SqlSession;
import com.example.minimybatis.mapping.MappedStatement;
import com.example.minimybatis.mapping.SqlCommandType;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;

/**
 * Mapper 接口动态代理。
 *
 * @param <T> Mapper 接口类型
 */
public class MapperProxy<T> implements InvocationHandler {
    /**
     * 当前 SqlSession。
     */
    private final SqlSession sqlSession;

    /**
     * Mapper 接口类型。
     */
    private final Class<T> mapperInterface;

    /**
     * 创建 Mapper 代理。
     *
     * @param sqlSession 当前 SqlSession
     * @param mapperInterface Mapper 接口类型
     */
    public MapperProxy(SqlSession sqlSession, Class<T> mapperInterface) {
        this.sqlSession = sqlSession;
        this.mapperInterface = mapperInterface;
    }

    /**
     * 拦截 Mapper 接口方法调用。
     *
     * @param proxy 代理对象
     * @param method 被调用的方法
     * @param args 方法参数
     * @return SQL 执行结果
     */
    @Override
    public Object invoke(Object proxy, Method method, Object[] args) {
        if (Object.class.equals(method.getDeclaringClass())) {
            return invokeObjectMethod(proxy, method, args);
        }
        String statementId = mapperInterface.getName() + "." + method.getName();
        Object parameter = args == null || args.length == 0 ? null : args[0];
        MappedStatement mappedStatement = sqlSession.getConfiguration().getMappedStatement(statementId);
        if (SqlCommandType.SELECT.equals(mappedStatement.getSqlCommandType())) {
            if (java.util.List.class.isAssignableFrom(method.getReturnType())) {
                return sqlSession.selectList(statementId, parameter);
            }
            return sqlSession.selectOne(statementId, parameter);
        }
        int affectedRows = executeUpdate(statementId, parameter, mappedStatement.getSqlCommandType());
        return adaptAffectedRows(method, affectedRows);
    }

    /**
     * 根据 SQL 命令类型调用 SqlSession 对应的增删改 API。
     *
     * @param statementId SQL 映射 ID
     * @param parameter SQL 参数
     * @param sqlCommandType SQL 命令类型
     * @return 影响行数
     */
    private int executeUpdate(String statementId, Object parameter, SqlCommandType sqlCommandType) {
        if (SqlCommandType.INSERT.equals(sqlCommandType)) {
            return sqlSession.insert(statementId, parameter);
        }
        if (SqlCommandType.UPDATE.equals(sqlCommandType)) {
            return sqlSession.update(statementId, parameter);
        }
        if (SqlCommandType.DELETE.equals(sqlCommandType)) {
            return sqlSession.delete(statementId, parameter);
        }
        throw new UnsupportedOperationException("Unsupported SQL command type: " + sqlCommandType);
    }

    /**
     * 把影响行数转换成 Mapper 方法声明的返回类型。
     *
     * @param method Mapper 方法
     * @param affectedRows 影响行数
     * @return Mapper 方法返回值
     */
    private Object adaptAffectedRows(Method method, int affectedRows) {
        Class<?> returnType = method.getReturnType();
        if (void.class.equals(returnType)) {
            return null;
        }
        if (int.class.equals(returnType) || Integer.class.equals(returnType)) {
            return affectedRows;
        }
        if (long.class.equals(returnType) || Long.class.equals(returnType)) {
            return (long) affectedRows;
        }
        if (boolean.class.equals(returnType) || Boolean.class.equals(returnType)) {
            return affectedRows > 0;
        }
        throw new UnsupportedOperationException("Unsupported mapper return type for update statement: " + returnType.getName());
    }

    /**
     * 处理 Object 自带方法。
     *
     * @param proxy 代理对象
     * @param method 被调用的方法
     * @param args 方法参数
     * @return Object 方法结果
     */
    private Object invokeObjectMethod(Object proxy, Method method, Object[] args) {
        String methodName = method.getName();
        if ("toString".equals(methodName)) {
            return mapperInterface.getName() + " proxy";
        }
        if ("hashCode".equals(methodName)) {
            return System.identityHashCode(proxy);
        }
        if ("equals".equals(methodName)) {
            return proxy == args[0];
        }
        throw new UnsupportedOperationException("Unsupported Object method: " + methodName);
    }
}
