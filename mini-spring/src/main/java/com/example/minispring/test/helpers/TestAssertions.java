package com.example.minispring.test.helpers;

/**
 * 测试断言工具类。
 *
 * <p>这里不引入 JUnit，保持 mini-spring 零第三方测试依赖，所以用简单方法抛异常表示失败。</p>
 */
public final class TestAssertions {
    /**
     * 工具类不需要创建实例。
     */
    private TestAssertions() {
    }

    /**
     * 断言条件为 true。
     *
     * @param condition 条件
     * @param message 失败信息
     */
    public static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }

    /**
     * 断言两个对象是同一个实例。
     *
     * @param expected 期望实例
     * @param actual 实际实例
     * @param message 失败信息
     */
    public static void assertSame(Object expected, Object actual, String message) {
        if (expected != actual) {
            throw new IllegalStateException(message);
        }
    }

    /**
     * 断言两个对象不是同一个实例。
     *
     * @param unexpected 不期望的实例
     * @param actual 实际实例
     * @param message 失败信息
     */
    public static void assertNotSame(Object unexpected, Object actual, String message) {
        if (unexpected == actual) {
            throw new IllegalStateException(message);
        }
    }

    /**
     * 断言两个字符串相等。
     *
     * @param expected 期望值
     * @param actual 实际值
     * @param message 失败信息
     */
    public static void assertEquals(String expected, String actual, String message) {
        if (!expected.equals(actual)) {
            throw new IllegalStateException(message + ", expected=" + expected + ", actual=" + actual);
        }
    }
}
