package com.example.minispringmvcexample.controller;

import com.example.minispringmvc.annotation.Controller;
import com.example.minispringmvc.annotation.GetMapping;
import com.example.minispringmvc.annotation.ResponseBody;
import com.example.minispringmvcexample.model.ApiResponse;

import java.util.Map;

/**
 * 健康检查 Controller。
 *
 * <p>很多 Web 服务都会提供健康检查接口，方便浏览器、脚本或运维系统确认应用是否启动成功。</p>
 */
// 把当前类注册为 MVC Controller，DispatcherServlet 会扫描它的方法映射。
@Controller
// 让当前 Controller 的所有返回值默认直接写入 HTTP 响应体。
@ResponseBody
// 健康检查控制器，专门提供一个判断应用是否启动成功的接口。
public class HealthController {
    /**
     * 健康检查接口。
     *
     * <p>接口：GET /api/health</p>
     *
     * @return 应用状态
     */
    // 把 GET /api/health 映射到 health 方法。
    @GetMapping("/api/health")
    // 返回统一 API 响应，data 部分是一个状态 Map。
    public ApiResponse<Map<String, String>> health() {
        // 构造成功响应，告诉调用方应用状态和当前框架名。
        return ApiResponse.ok(Map.of("status", "UP", "framework", "mini-spring-mvc"));
    }
}
