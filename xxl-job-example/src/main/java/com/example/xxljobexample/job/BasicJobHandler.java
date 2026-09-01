package com.example.xxljobexample.job;

import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 最基础的 XXL-JOB 任务示例。
 */
@Component
public class BasicJobHandler {

    /**
     * 不需要参数的普通任务。
     */
    @XxlJob("helloJobHandler")
    public void helloJobHandler() {
        String message = "普通任务执行成功，时间=" + LocalDateTime.now()
                + "，线程=" + Thread.currentThread().getName();
        System.out.println(message);
        XxlJobHelper.handleSuccess(message);
    }

    /**
     * 从 Admin 的“任务参数”输入框读取文本。
     */
    @XxlJob("parameterJobHandler")
    public void parameterJobHandler() {
        String parameter = XxlJobHelper.getJobParam();
        if (parameter == null || parameter.isBlank()) {
            parameter = "（没有传入参数）";
        }
        String message = "参数任务收到：" + parameter;
        System.out.println(message);
        XxlJobHelper.handleSuccess(message);
    }
}
