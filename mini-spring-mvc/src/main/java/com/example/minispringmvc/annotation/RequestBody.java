package com.example.minispringmvc.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 请求体注解。
 *
 * <p>当前教学版只实现最小能力：把 HTTP 请求体原样读取成字符串。
 * 暂不做 JSON 到 Java 对象的反序列化，因为那会牵涉比较多额外规则。</p>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.PARAMETER)
public @interface RequestBody {
}
