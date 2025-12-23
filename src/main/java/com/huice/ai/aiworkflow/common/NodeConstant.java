package com.huice.ai.aiworkflow.common;

/**
 * @author PG Thinker
 * @github https://github.com/NingNing0111
 * @blog https://pgthinker.me
 * @email zdncode@gmail.com
 * @time 2025-12-23 10:05
 * @description 节点执行状态
 */
public interface NodeConstant {
    String DEFAULT_START_ID = "START";
    String DEFAULT_END_ID = "END";
    String NEXT_NODE_FIELD = "sourceHandle";
    // 节点执行异常
    int NODE_PROCESS_STATUS_FAIL = -1;
    // 节点就绪
    int NODE_PROCESS_STATUS_READY = 1;
    // 节点执行中
    int NODE_PROCESS_STATUS_DOING = 2;
    // 节点执行成功
    int NODE_PROCESS_STATUS_SUCCESS = 3;
}
