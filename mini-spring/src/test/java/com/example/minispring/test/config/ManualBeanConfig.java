package com.example.minispring.test.config;

import com.example.minispring.annotation.Bean;
import com.example.minispring.annotation.Configuration;
import com.example.minispring.test.external.ExternalMessageClient;
import com.example.minispring.test.repository.UserRepository;

/**
 * 演示 {@code @Configuration + @Bean} 的配置类。
 *
 * <p>{@link ExternalMessageClient} 没有标注 {@code @Component}，
 * 容器扫描时不会直接把它注册为 Bean。这里通过 {@code @Bean} 方法手动创建它，
 * 再把方法返回值交给容器管理。</p>
 */
@Configuration
public class ManualBeanConfig {
    /**
     * 手动声明一个 Bean。
     *
     * <p>方法参数 {@code UserRepository} 会由容器自动注入。这说明 {@code @Bean} 方法
     * 不只能 new 对象，也可以使用容器里已有的依赖来组装对象。</p>
     *
     * @param userRepository 用户仓储，由容器注入
     * @return 外部消息客户端
     */
    @Bean
    public ExternalMessageClient externalMessageClient(UserRepository userRepository) {
        return new ExternalMessageClient(userRepository);
    }
}
