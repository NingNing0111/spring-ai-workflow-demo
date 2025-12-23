package com.huice.ai.aiworkflow.data;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * @author PG Thinker
 * @github https://github.com/NingNing0111
 * @blog https://pgthinker.me
 * @email zdncode@gmail.com
 * @time 2025-11-03 13:17
 * @description 节点执行结果 每个节点执行完后 会有输出数据
 */
@Data
@Builder
public class NodeProcessResult implements Serializable {

    // 执行结果
    private List<NodeIOData> content = new ArrayList<>();

    /**
     * 条件执行时使用
     */
    private String sourceHandle;
}
