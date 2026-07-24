package com.example.minispring.test.processor;

import com.example.minispring.annotation.Component;
import com.example.minispring.beans.factory.config.BeanPostProcessor;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 测试用 BeanPostProcessor。
 *
 * <p>它记录每个 Bean 的 before/after 调用次数，用来验证容器确实执行了扩展点。</p>
 */
@Component
public class LifecycleTraceBeanPostProcessor implements BeanPostProcessor {
    private final Map<String, Integer> beforeCounts = new LinkedHashMap<>();
    private final Map<String, Integer> afterCounts = new LinkedHashMap<>();

    /**
     * Bean 初始化前记录一次调用。
     *
     * @param bean 当前 Bean 实例
     * @param beanName Bean 名称
     * @return 原 Bean
     */
    @Override
    public Object postProcessBeforeInitialization(Object bean, String beanName) {
        beforeCounts.merge(beanName, 1, Integer::sum);
        System.out.println("[test] BeanPostProcessor before: " + beanName);
        return bean;
    }

    /**
     * Bean 初始化后记录一次调用。
     *
     * @param bean 当前 Bean 实例
     * @param beanName Bean 名称
     * @return 原 Bean
     */
    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) {
        afterCounts.merge(beanName, 1, Integer::sum);
        System.out.println("[test] BeanPostProcessor after: " + beanName);
        return bean;
    }

    /**
     * 判断某个 Bean 是否执行过 before 回调。
     *
     * @param beanName Bean 名称
     * @return 执行过返回 true
     */
    public boolean hasBefore(String beanName) {
        return beforeCounts.containsKey(beanName);
    }

    /**
     * 判断某个 Bean 是否执行过 after 回调。
     *
     * @param beanName Bean 名称
     * @return 执行过返回 true
     */
    public boolean hasAfter(String beanName) {
        return afterCounts.containsKey(beanName);
    }
}
