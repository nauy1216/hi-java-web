package com.example.xxljobexample.job;

import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import org.springframework.stereotype.Component;

/**
 * 分片广播任务示例。
 */
@Component
public class ShardingJobHandler {

    /**
     * 分片索引从 0 开始；例如 2 个分片时会得到 0/2 和 1/2。
     */
    @XxlJob("shardingJobHandler")
    public void shardingJobHandler() {
        int shardIndex = XxlJobHelper.getShardIndex();
        int shardTotal = XxlJobHelper.getShardTotal();
        String message = "分片任务执行：当前分片=" + shardIndex + "/" + shardTotal;
        System.out.println(message);
        XxlJobHelper.handleSuccess(message);
    }
}
