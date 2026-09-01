# Spring Boot 整合 XXL-JOB

## 依赖

`build.gradle` 引入了 `spring-boot-starter-web` 和 `com.xuxueli:xxl-job-core:3.4.2`。XXL-JOB 核心包提供执行器、`@XxlJob` 注解和任务上下文 API。

## 配置

`application.yml` 中最重要的配置是：

```yaml
xxl:
  job:
    admin:
      addresses: http://127.0.0.1:8080
      access-token: default_token
    executor:
      appname: xxl-job-example-executor
      port: 9999
```

`addresses` 是本机执行器访问 Admin 的根地址，不要拼接网页路径；`appname` 必须与 Admin 中执行器的 AppName 一致；`port` 是执行器接收任务回调的端口。

## Bean 初始化

`XxlJobExecutorConfig` 创建 `XxlJobSpringExecutor`，把配置逐项传入执行器。Spring 容器启动时执行器会启动内嵌服务并向 Admin 注册，应用停止时由 Spring 调用销毁逻辑，完成优雅下线。

## 为什么地址使用 127.0.0.1

本示例选择 A 方案：Admin 在 Docker 中运行，执行器在宿主机运行。Docker 发布了 Admin 的 `8080` 端口，所以宿主机上的 Spring Boot 使用 `127.0.0.1:8080` 可以访问它。

如果以后把执行器也放进 Compose，配置应改成 Compose 服务名，例如 `http://xxl-job-admin:8080`，不能继续使用 `127.0.0.1`。

## 启动和检查

```bash
./gradlew :xxl-job-example:bootRun
curl http://127.0.0.1:8081/demo/status
```

执行器成功注册后，Admin 的“执行器”页面会出现在线地址。执行器日志目录默认为模块目录下的 `logs/xxl-job`。
