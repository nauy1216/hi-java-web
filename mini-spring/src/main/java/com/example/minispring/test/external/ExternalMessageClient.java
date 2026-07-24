package com.example.minispring.test.external;

import com.example.minispring.test.repository.UserRepository;

/**
 * 模拟第三方外部类。
 *
 * <p>这个类故意不标注 {@code @Component}，用来模拟“类不是我们写的，不能直接加注解”
 * 这种真实场景。它会通过 {@code @Configuration + @Bean} 被注册进容器。</p>
 */
public class ExternalMessageClient {
    private final UserRepository userRepository;

    /**
     * 创建外部消息客户端。
     *
     * @param userRepository 用户仓储依赖
     */
    public ExternalMessageClient(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * 构造消息内容。
     *
     * @param userId 用户 ID
     * @return 消息内容
     */
    public String buildMessage(long userId) {
        return "message to " + userRepository.findNameById(userId);
    }
}
