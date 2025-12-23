package com.huice.ai.aiworkflow.entity;

/**
 * @author PG Thinker
 * @github https://github.com/NingNing0111
 * @blog https://pgthinker.me
 * @email zdncode@gmail.com
 * @time 2025-11-21 14:05
 * @description 存储的边数据
 */
public interface EdgeDetail {

    /** 边唯一 ID */
    String getId();

    /** 所属工作流 ID */
    String getWorkflowId();

    /** 起始节点 ID */
    String getFromNodeId();

    /** 目标节点 ID */
    String getToNodeId();

    /** 条件边 */
    String getSourceHandle();
}
