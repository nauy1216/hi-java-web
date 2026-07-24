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
@Controller
@ResponseBody
public class HealthController {
    /**
     * 健康检查接口。
     *
     * <p>接口：GET /api/health</p>
     *
     * @return 应用状态
     */
    @GetMapping("/api/health")
    public ApiResponse<Map<String, String>> health() {
        return ApiResponse.ok(Map.of("status", "UP", "framework", "mini-spring-mvc"));
    }
}
