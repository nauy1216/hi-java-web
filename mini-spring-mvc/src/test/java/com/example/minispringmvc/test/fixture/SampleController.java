package com.example.minispringmvc.test.fixture;

import com.example.minispringmvc.annotation.Controller;
import com.example.minispringmvc.annotation.ExceptionHandler;
import com.example.minispringmvc.annotation.RequestMapping;
import com.example.minispringmvc.annotation.RequestMethod;
import com.example.minispringmvc.annotation.RequestParam;
import com.example.minispringmvc.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;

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

    /**
     * 测试请求参数绑定和类型转换。
     *
     * @param name 字符串请求参数
     * @param age 整数请求参数
     * @return 响应文本
     */
    @ResponseBody
    @RequestMapping(value = "/student", method = RequestMethod.GET)
    public String student(@RequestParam("name") String name, @RequestParam("age") Integer age) {
        return name + ":" + age;
    }

    /**
     * 测试默认值。
     *
     * @param page 页码
     * @return 响应文本
     */
    @ResponseBody
    @RequestMapping(value = "/page", method = RequestMethod.GET)
    public String page(@RequestParam(value = "page", defaultValue = "1") int page) {
        return "page=" + page;
    }

    /**
     * 测试可选参数。
     *
     * @param keyword 可选搜索关键字
     * @return 响应文本
     */
    @ResponseBody
    @RequestMapping(value = "/search", method = RequestMethod.GET)
    public String search(@RequestParam(value = "keyword", required = false) String keyword) {
        return keyword == null ? "empty" : keyword;
    }

    /**
     * 测试 Servlet 原生 request 对象注入。
     *
     * @param request 当前 HTTP 请求
     * @return 请求方法
     */
    @ResponseBody
    @RequestMapping(value = "/method", method = RequestMethod.GET)
    public String method(HttpServletRequest request) {
        return request.getMethod();
    }

    /**
     * 测试 Controller 执行异常。
     */
    @ResponseBody
    @RequestMapping(value = "/boom", method = RequestMethod.GET)
    public String boom() {
        throw new IllegalStateException("boom");
    }

    /**
     * 测试简化版 @ExceptionHandler。
     *
     * @param exception Controller 抛出的异常
     * @return 异常处理响应
     */
    @ResponseBody
    @ExceptionHandler(IllegalArgumentException.class)
    public String handleIllegalArgument(IllegalArgumentException exception) {
        return "handled:" + exception.getMessage();
    }

    /**
     * 测试局部异常处理。
     */
    @ResponseBody
    @RequestMapping(value = "/handled-error", method = RequestMethod.GET)
    public String handledError() {
        throw new IllegalArgumentException("bad argument");
    }
}
