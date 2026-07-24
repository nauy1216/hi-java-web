package com.example.minispringmvc.test.fixture;

import com.example.minispringmvc.annotation.Controller;
import com.example.minispringmvc.annotation.RequestMapping;
import com.example.minispringmvc.annotation.RequestMethod;
import com.example.minispringmvc.annotation.ResponseBody;

/**
 * 测试用 Controller。
 *
 * <p>它只标注 {@code @Controller}，没有额外标 {@code @Component}。
 * 这可以验证 mini-spring 对组合注解的支持，也能给 HandlerMapping 测试提供稳定的接口样本。</p>
 */
@Controller
@RequestMapping("/api")
public class SampleController {
    /**
     * 测试 GET 请求映射。
     *
     * @return 响应文本
     */
    @ResponseBody
    @RequestMapping(value = "/hello", method = RequestMethod.GET)
    public String hello() {
        return "hello mini mvc";
    }

    /**
     * 测试 POST 请求映射。
     *
     * @return 响应文本
     */
    @ResponseBody
    @RequestMapping(value = "/create", method = RequestMethod.POST)
    public String create() {
        return "created";
    }
}
