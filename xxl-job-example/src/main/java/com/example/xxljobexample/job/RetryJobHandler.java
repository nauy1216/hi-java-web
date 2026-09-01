package com.example.xxljobexample.job;

import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * 失败重试示例。
 */
@Component
public class RetryJobHandler {

    private final AtomicInteger invocationCount = new AtomicInteger();

    /**
     * 第一次调用主动失败，后续调用成功，便于观察 Admin 的重试记录。
     * 这是教学代码；生产任务应使用业务唯一键实现真正的幂等处理。
     */
    @XxlJob("retryJobHandler")
    public void retryJobHandler() {
        int currentCount = invocationCount.incrementAndGet();
        if (currentCount == 1) {
            String message = "教学示例：第一次执行故意失败，请观察调度中心重试";
            System.out.println(message);
            XxlJobHelper.handleFail(message);
            return;
        }

        String message = "第 " + currentCount + " 次执行成功";
        System.out.println(message);
        XxlJobHelper.handleSuccess(message);
    }
}
