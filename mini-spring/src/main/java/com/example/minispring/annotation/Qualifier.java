package com.example.minispring.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 按名称限定要注入的 Bean。
 *
 * <p>当一个接口存在多个实现类时，只靠类型无法判断应该注入哪一个。
 * {@code @Qualifier("beanName")} 可以明确告诉容器：请注入指定名称的 Bean。</p>
 *
 * <p>mini-spring 当前支持两种使用位置：</p>
 *
 * <ol>
 *   <li>字段注入：配合 {@code @Autowired} 标注在字段上</li>
 *   <li>构造器注入：标注在构造器参数上</li>
 * </ol>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.PARAMETER})
public @interface Qualifier {
    /**
     * 指定 Bean 名称。
     *
     * @return 要注入的 Bean 名称
     */
    String value();
}
