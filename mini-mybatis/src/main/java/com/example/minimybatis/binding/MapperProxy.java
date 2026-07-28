package com.example.minimybatis.binding;

import com.example.minimybatis.session.SqlSession;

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
        if (java.util.List.class.isAssignableFrom(method.getReturnType())) {
            return sqlSession.selectList(statementId, parameter);
        }
        return sqlSession.selectOne(statementId, parameter);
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
